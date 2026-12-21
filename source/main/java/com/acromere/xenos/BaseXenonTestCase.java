package com.acromere.xenos;

import com.acromere.product.ProductCard;
import com.acromere.util.FileUtil;
import com.acromere.util.OperatingSystem;
import com.acromere.util.ThreadUtil;
import com.acromere.xenon.ProgramSettings;
import com.acromere.xenon.SettingsManager;
import com.acromere.xenon.Xenon;
import com.acromere.xenon.XenonMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static com.acromere.xenon.test.ProgramTestConfig.LONG_TIMEOUT;

/**
 * The super class for {@link BasePartXenonTestCase} and {@link BaseFullXenonTestCase}
 * classes. This class should not be subclassed directly by tests, but should
 * use one of the previous classes.
 */
public abstract class BaseXenonTestCase extends BaseForAllTests {

	public static final String SAMPLE_PROGRAM_HOME = "/opt/xenon";
	public static final String SAMPLE_PROGRAM_HOME_MACOS = "/Applications/Xenon.app";
	public static final String SAMPLE_PROGRAM_HOME_WINDOWS = "C:\\Program Files\\Xenon";
	public static final String SAMPLE_PROGRAM_LAUNCHER = SAMPLE_PROGRAM_HOME  + "/bin/xenon";
	public static final String SAMPLE_PROGRAM_LAUNCHER_MACOS = SAMPLE_PROGRAM_HOME_MACOS + "/Contents/MacOS/Xenon";
	public static final String SAMPLE_PROGRAM_LAUNCHER_WINDOWS = SAMPLE_PROGRAM_HOME_WINDOWS + "\\Xenon.exe";

	private Xenon program;

	static {
		runHeadless();
	}

	@BeforeEach
	protected void setup() throws Exception {
		if( OperatingSystem.isWindows() ) {
			//System.setProperty( OperatingSystem.JPACKAGE_APP_ROOT, SAMPLE_PROGRAM_HOME_WINDOWS );
			System.setProperty( OperatingSystem.JPACKAGE_APP_PATH, SAMPLE_PROGRAM_LAUNCHER_WINDOWS );
		} else if( OperatingSystem.isMac() ) {
			//System.setProperty( OperatingSystem.JPACKAGE_APP_ROOT, SAMPLE_PROGRAM_HOME_MACOS );
			System.setProperty( OperatingSystem.JPACKAGE_APP_PATH, SAMPLE_PROGRAM_LAUNCHER_MACOS );
		} else {
			//System.setProperty( OperatingSystem.JPACKAGE_APP_ROOT, SAMPLE_PROGRAM_HOME );
			System.setProperty( OperatingSystem.JPACKAGE_APP_PATH, SAMPLE_PROGRAM_LAUNCHER );
		}

		super.setup();

		// Remove the existing program data folder
		String suffix = "-" + XenonMode.TEST;
		ProductCard metadata = ProductCard.card( Xenon.class );
		Path programDataFolder = OperatingSystem.getUserProgramDataFolder( metadata.getArtifact() + suffix, metadata.getName() + suffix );

		// Try to clean up the program data folder, but don't fail if we can't
		try {
			FileUtil.delete( programDataFolder );
		} catch( IOException exception ) {
			// Ignore
		}

		program = new Xenon();
	}

	@AfterEach
	protected void teardown() throws Exception {
		if( program == null ) return;

		cleanupSettings();
	}

	private void cleanupSettings() {
		SettingsManager settingsManager = program.getSettingsManager();
		if( settingsManager == null ) return;

		// This fixes the problem where unexpected workspaces were being restored
		// and there was not an active workarea.
		settingsManager.getSettings( ProgramSettings.BASE ).delete();
	}

	protected Xenon getProgram() {
		return program;
	}

	private static void runHeadless() {
		// Set java.awt.headless to true when running tests in headless mode
		// This is not needed if using Monocle, but just to be safe
		System.setProperty( "java.awt.headless", "true" );

		// Use Monocle to run UI tests
		// <!-- https://wiki.openjdk.java.net/display/OpenJFX/Monocle -->
		System.setProperty( "glass.platform", "Headless" );

		// Set prism.order to sw when running tests in headless mode
		//
		// This fixes the following error:
		// X Error of failed request:  BadDrawable (invalid Pixmap or Window parameter)
		// Major opcode of failed request:  152 (GLX)
		// 	 Minor opcode of failed request:  29 (X_GLXGetDrawableAttributes)
		System.setProperty( "prism.order", "sw" );

		// Not sure what this setting does, but it's in all the examples found
		//System.setProperty( "prism.text", "t2k" );

		// Set testfx.setup.timeout to a reasonable time
		// 5000 - GitHub Actions, Mintbox Mini
		//  | Slower computers
		//  |
		//  | Faster computers
		// 1000 - AMD Threadripper, Intel i9</pre>
		System.setProperty( "testfx.setup.timeout", "5000" );
	}

	private boolean aggressiveDelete( Path path ) throws IOException {
		// NOTE It has been determined that the StoredSettings can cause problems.
		// The StoredSettings class can put these files back due to the delayed
		// persist nature of StoredSettings. Be sure to also delete settings in
		// teardown methods to reduce test cross-contamination.

		long limit = System.currentTimeMillis() + LONG_TIMEOUT;
		IOException exception = null;
		while( Files.exists( path ) && System.currentTimeMillis() < limit ) {
			try {
				FileUtil.delete( path );
			} catch( IOException deleteException ) {
				exception = deleteException;
				ThreadUtil.pause( 10 );
			}
		}

		// Check for a timeout
		if( System.currentTimeMillis() >= limit && exception != null ) throw exception;

		return !Files.exists( path );
	}

}
