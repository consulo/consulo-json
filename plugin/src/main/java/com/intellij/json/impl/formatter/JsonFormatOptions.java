// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.json.impl.formatter;

import consulo.language.codeStyle.WrapType;
import consulo.language.codeStyle.property.CodeStyleValues;

/**
 * What a block needs, asked once for the file.
 */
record JsonFormatOptions(WrapType objectWrapping, WrapType arrayWrapping, JsonPropertyAlignment propertyAlignment) {
    static JsonFormatOptions of(CodeStyleValues values) {
        return new JsonFormatOptions(
            values.get(JsonCodeStyle.OBJECT_WRAPPING),
            values.get(JsonCodeStyle.ARRAY_WRAPPING),
            values.get(JsonCodeStyle.PROPERTY_ALIGNMENT)
        );
    }
}
