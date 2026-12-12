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
package eu.softpol.lib.jgpio.internal.mock;

import static eu.softpol.lib.jgpio.internal.ArgCheck.checkNonNull;

import eu.softpol.lib.jgpio.Jgpio;
import eu.softpol.lib.jgpio.mock.ChipProbe;
import eu.softpol.lib.jgpio.mock.JgpioMock;
import java.util.List;
import org.jspecify.annotations.Nullable;

public class JgpioMockImpl implements JgpioMock {

  private final List<MockChipProbe> chips;
  private final MockJgpio jgpio;

  public JgpioMockImpl(List<MockChipProbe> chips, @Nullable String version) {
    this.chips = List.copyOf(chips);
    this.jgpio = new MockJgpio(this.chips, version);
  }

  @Override
  public Jgpio jgpio() {
    return jgpio;
  }

  @Override
  public ChipProbe chip(String name) {
    checkNonNull(name, "name");
    return chips.stream()
        .filter(chip -> name.equals(chip.name()))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("No mock chip with name '" + name + "'"));
  }
}
