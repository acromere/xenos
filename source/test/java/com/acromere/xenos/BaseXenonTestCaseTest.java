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

}
