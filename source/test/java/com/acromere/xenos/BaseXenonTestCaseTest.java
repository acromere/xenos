package com.acromere.xenos;

import com.acromere.util.OperatingSystem;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class BaseXenonTestCaseTest extends BaseXenonTestCase {

	@Test
	void checkSetup() {
		if( OperatingSystem.isWindows() ) {
			assertThat( System.getProperty( OperatingSystem.JPACKAGE_APP_PATH ) ).isEqualTo( "C:\\Program Files\\Xenon" );
		} else if( OperatingSystem.isMac() ) {
			assertThat( System.getProperty( OperatingSystem.JPACKAGE_APP_PATH ) ).isEqualTo( "/Applications/Xenon.app" );
		} else {
			assertThat( System.getProperty( OperatingSystem.JPACKAGE_APP_PATH ) ).isEqualTo( "/opt/xenon/bin/Xenon" );
		}
	}

	@Test
	void checkAppRoot() {
		if( OperatingSystem.isWindows() ) {
			assertThat( OperatingSystem.getJavaJPackageRoot() ).isEqualTo( "C:\\Program Files\\Xenon" );
		} else if( OperatingSystem.isMac() ) {
			assertThat( OperatingSystem.getJavaJPackageRoot() ).isEqualTo( "/Applications/Xenon.app" );
		} else {
			assertThat( OperatingSystem.getJavaJPackageRoot() ).isEqualTo( "/opt/xenon" );
		}
	}

	@Test
	void checkAppLauncherPath() {
		if( OperatingSystem.isWindows() ) {
			assertThat( OperatingSystem.getJavaLauncherPath() ).isEqualTo( "C:\\Program Files\\Xenon\\Xenon.exe" );
		} else if( OperatingSystem.isMac() ) {
			assertThat( OperatingSystem.getJavaLauncherPath() ).isEqualTo( "/Applications/Xenon.app/Contents/MacOS/Xenon" );
		} else {
			assertThat( OperatingSystem.getJavaLauncherPath() ).isEqualTo( "/opt/xenon/bin/xenon" );
		}
	}

}
