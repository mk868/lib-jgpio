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
package eu.softpol.lib.jgpio.mock;

import static eu.softpol.lib.jgpio.internal.ArgCheck.checkNonNull;

import eu.softpol.lib.jgpio.Jgpio;
import eu.softpol.lib.jgpio.internal.mock.JgpioMockBuilderImpl;
import java.nio.file.Path;
import java.util.function.Consumer;
import org.jspecify.annotations.Nullable;

/// Entry point of the mock: builds the mocked GPIO setup and gives access to it through probes.
///
/// Pass [#jgpio()] to the code under test. Use [#chip(String)] in the test to set input values and
/// verify outputs. Probes stay usable after the code under test closes its chips.
///
/// ```java
/// var mock = JgpioMock.builder()
///     .chip("gpiochip0", c -> c
///         .label("pinctrl-rp1")
///         .line(14, "GPIO14")
///         .line(15, "GPIO15"))
///     .build();
///
/// var lamp = new Lamp(mock.jgpio());
/// var chip = mock.chip("gpiochip0");
/// chip.line("GPIO15").setInputLevel(InputLevel.HIGH);
/// lamp.update();
/// assertThat(chip.line("GPIO14").outputValue()).isTrue();
/// ```
public interface JgpioMock {

  /// Returns the mocked [Jgpio] API, which behaves like a real backend.
  ///
  /// @return the mocked API
  Jgpio jgpio();

  /// Returns the probe of the chip with the given name.
  ///
  /// @param name the chip name, e.g. `gpiochip0`
  /// @return the chip probe
  /// @throws IllegalArgumentException if no such chip was configured
  ChipProbe chip(String name);

  /// Creates a builder of an empty mock, without chips.
  ///
  /// @return a new builder
  static Builder builder() {
    return new JgpioMockBuilderImpl();
  }

  /// Builder of the [JgpioMock].
  ///
  /// A chip has a name of the form `gpiochipN`, a number `N` and a path `/dev/gpiochipN`, any of
  /// them can be used to add it. Names and numbers must be unique, labels may repeat.
  interface Builder {

    /// Adds a chip by its name.
    ///
    /// @param name        the chip name, of the form `gpiochipN`, e.g. `gpiochip0`
    /// @param chipBuilder configures the chip
    /// @return this builder
    /// @throws IllegalArgumentException if the name has another form, or the chip is already
    ///                                  defined
    Builder chip(String name, Consumer<ChipBuilder> chipBuilder);

    /// Adds a chip by its number, the chip is named `gpiochipN`.
    ///
    /// @param number      the chip number, e.g. `0` for `gpiochip0`
    /// @param chipBuilder configures the chip
    /// @return this builder
    /// @throws IllegalArgumentException if the number is negative, or the chip is already defined
    Builder chip(int number, Consumer<ChipBuilder> chipBuilder);

    /// Adds a chip by its device path, the chip is named after the file name.
    ///
    /// @param path        the device path, e.g. `/dev/gpiochip0`
    /// @param chipBuilder configures the chip
    /// @return this builder
    /// @throws IllegalArgumentException if the file name doesn't have the form `gpiochipN`, or the
    ///                                  chip is already defined
    Builder chip(Path path, Consumer<ChipBuilder> chipBuilder);

    /// Sets the value returned by [Jgpio#version()], `"mock"` by default.
    ///
    /// @param version the libgpiod version to report, `null` simulates a backend without one
    /// @return this builder
    Builder version(@Nullable String version);

    /// Builds the mock.
    ///
    /// @return the mock
    JgpioMock build();
  }

  /// Configures a [eu.softpol.lib.jgpio.Chip].
  ///
  /// Like on a real chip, lines are numbered `0..n-1` without gaps: offsets below the highest
  /// configured one that were not configured become unnamed lines with the default state.
  interface ChipBuilder {

    /// Sets the chip label, empty by default.
    ///
    /// @param label the label, e.g. `pinctrl-rp1`
    /// @return this builder
    ChipBuilder label(String label);

    /// Adds a line.
    ///
    /// @param offset      the line offset
    /// @param lineBuilder configures the line
    /// @return this builder
    /// @throws IllegalArgumentException if the offset is negative or already defined
    ChipBuilder line(int offset, Consumer<LineBuilder> lineBuilder);

    /// Adds a named line with the default state.
    ///
    /// @param offset the line offset
    /// @param name   the line name, e.g. `GPIO14`
    /// @return this builder
    /// @throws IllegalArgumentException if the offset is negative or already defined
    default ChipBuilder line(int offset, String name) {
      checkNonNull(name, "name");
      line(offset, l -> l.name(name));
      return this;
    }
  }

  /// Configures a [eu.softpol.lib.jgpio.Line].
  interface LineBuilder {

    /// Sets the line name, unnamed by default.
    ///
    /// @param name the line name, e.g. `GPIO14`
    /// @return this builder
    LineBuilder name(String name);

    /// Sets the initial input level, [InputLevel#HIGH_IMPEDANCE] by default.
    ///
    /// @param level the initial level, see [LineProbe#setInputLevel(InputLevel)]
    /// @return this builder
    LineBuilder inputLevel(InputLevel level);

    /// Marks the line as requested by another application from the start, see
    /// [LineProbe#setExternallyRequested(MockLineRequest)].
    ///
    /// @param request the request of the other application
    /// @return this builder
    LineBuilder externallyRequested(MockLineRequest request);
  }
}
