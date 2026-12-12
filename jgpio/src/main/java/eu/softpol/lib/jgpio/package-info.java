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
/// The libgpiod (v1 and v2) bindings for Java.
///
/// Start with [Jgpio#getInstance()], which selects the backend for the installed libgpiod.
/// For tests without hardware, see [eu.softpol.lib.jgpio.mock.JgpioMock].
@NullMarked
package eu.softpol.lib.jgpio;

import org.jspecify.annotations.NullMarked;
