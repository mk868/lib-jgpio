/*
 * Copyright 2024-2026 SOFT-POL
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package eu.softpol.lib.jgpio.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import eu.softpol.lib.jgpio.JgpioException;
import eu.softpol.lib.jgpio.internal.LibDiscovery.LibgpiodVersion;
import eu.softpol.lib.jgpio.internal.testdata.foobar_h;
import eu.softpol.lib.jgpio.internal.testdata.zip_h;
import org.junit.jupiter.api.Test;

class LibDiscoveryTest {

  @Test
  void tryToInitLibrary_loadsLibrary() {
    // GIVEN
    var generatedClass = zip_h.class;
    var libName = "zip"; // libzip.so is a part of the JDK

    // WHEN-THEN
    assertThatCode(() -> LibDiscovery.tryToInitLibrary(generatedClass, libName))
        .doesNotThrowAnyException();
  }

  @Test
  void tryToInitLibrary_throwWhenCannotLoadLibrary() {
    // GIVEN
    var generatedClass = foobar_h.class;
    var libName = "foobar"; // libfoobar.so doesn't exist, cannot be loaded

    // WHEN-THEN
    assertThatThrownBy(() -> LibDiscovery.tryToInitLibrary(generatedClass, libName))
        .isInstanceOf(JgpioException.class);
  }

  private static final String EXISTING_LIB = System.mapLibraryName("zip"); // part of the JDK
  private static final String MISSING_LIB = System.mapLibraryName("foobar");

  @Test
  void detectVersion_prefersV2() {
    assertThat(LibDiscovery.detectVersion(EXISTING_LIB, EXISTING_LIB))
        .isEqualTo(LibgpiodVersion.V2);
  }

  @Test
  void detectVersion_fallsBackToV1() {
    assertThat(LibDiscovery.detectVersion(MISSING_LIB, EXISTING_LIB))
        .isEqualTo(LibgpiodVersion.V1);
  }

  @Test
  void detectVersion_throwWhenCannotOpenLibrary() {
    assertThatThrownBy(() -> LibDiscovery.detectVersion(MISSING_LIB, MISSING_LIB))
        .isInstanceOf(JgpioException.class)
        .hasMessageStartingWith("Cannot open " + MISSING_LIB + " (libgpiod v2) nor "
                                + MISSING_LIB + " (libgpiod v1)")
        .hasCauseInstanceOf(IllegalArgumentException.class);
  }
}
