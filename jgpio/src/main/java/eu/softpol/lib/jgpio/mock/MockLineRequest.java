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

import eu.softpol.lib.jgpio.mock.MockLineRequest.AsInput;
import eu.softpol.lib.jgpio.mock.MockLineRequest.AsOutput;

/// A request of a mocked line: its direction and the name of the application that made it.
///
/// @see LineProbe#request()
/// @see LineProbe#setExternallyRequested(MockLineRequest)
public sealed interface MockLineRequest permits AsInput, AsOutput {

  /// Returns the name of the application that requested the line.
  ///
  /// @return the consumer name, e.g. `JGPIO`
  String consumer();

  /// The line is requested as an input.
  ///
  /// @param consumer the name of the application that requested the line
  record AsInput(String consumer) implements MockLineRequest {

    /// Creates an input request.
    ///
    /// @throws NullPointerException if `consumer` is `null`
    public AsInput {
      checkNonNull(consumer, "consumer");
    }
  }

  /// The line is requested as an output.
  ///
  /// @param consumer the name of the application that requested the line
  record AsOutput(String consumer) implements MockLineRequest {

    /// Creates an output request.
    ///
    /// @throws NullPointerException if `consumer` is `null`
    public AsOutput {
      checkNonNull(consumer, "consumer");
    }
  }

  /// Creates an input request.
  ///
  /// @param consumer the name of the application that requested the line
  /// @return the request
  static MockLineRequest asInput(String consumer) {
    return new AsInput(consumer);
  }

  /// Creates an output request.
  ///
  /// @param consumer the name of the application that requested the line
  /// @return the request
  static MockLineRequest asOutput(String consumer) {
    return new AsOutput(consumer);
  }
}
