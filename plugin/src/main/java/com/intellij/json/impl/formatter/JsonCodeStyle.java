// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.json.impl.formatter;

import com.intellij.json.JsonLanguage;
import consulo.json.localize.JsonLocalize;
import consulo.language.codeStyle.WrapType;
import consulo.language.codeStyle.localize.CodeStyleLocalize;
import consulo.language.codeStyle.property.CodeStyleChoice;
import consulo.language.codeStyle.property.CodeStyleChoices;
import consulo.language.codeStyle.property.CodeStyleProperty;
import consulo.language.codeStyle.property.CodeStylePropertyGroup;

import java.util.List;

/**
 * @author Mikhail Golubev
 */
public final class JsonCodeStyle {
    public static final CodeStylePropertyGroup GROUP = CodeStylePropertyGroup.create(JsonLanguage.INSTANCE.getID());

    public static final CodeStyleProperty<Boolean> SPACE_BEFORE_COLON = GROUP.bool("SPACE_BEFORE_COLON")
        .title(JsonLocalize.formatterSpace_before_colonLabel())
        .section(CodeStyleLocalize.groupSpacesOther())
        .build();

    public static final CodeStyleProperty<Boolean> SPACE_AFTER_COLON = GROUP.bool("SPACE_AFTER_COLON")
        .title(JsonLocalize.formatterSpace_after_colonLabel())
        .section(CodeStyleLocalize.groupSpacesOther())
        .defaultValue(true)
        .build();

    public static final CodeStyleProperty<Boolean> KEEP_TRAILING_COMMA = GROUP.bool("KEEP_TRAILING_COMMA")
        .title(JsonLocalize.formatterTrailing_commaLabel())
        .section(CodeStyleLocalize.wrappingKeepWhenReformatting())
        .build();

    // This was default policy for array elements wrapping in JavaScript's JSON.
    // CHOP_DOWN_IF_LONG seems more appropriate however for short arrays.
    public static final CodeStyleProperty<WrapType> ARRAY_WRAPPING = GROUP.choice("ARRAY_WRAPPING", CodeStyleChoices.WRAP)
        .title(JsonLocalize.formatterWrapping_arraysLabel())
        .section(JsonLocalize.formatterWrapping_arraysLabel())
        .defaultValue(WrapType.ALWAYS)
        .build();

    public static final CodeStyleProperty<WrapType> OBJECT_WRAPPING = GROUP.choice("OBJECT_WRAPPING", CodeStyleChoices.WRAP)
        .title(JsonLocalize.formatterObjectsLabel())
        .section(JsonLocalize.formatterObjectsLabel())
        .defaultValue(WrapType.ALWAYS)
        .build();

    private static final List<CodeStyleChoice<JsonPropertyAlignment>> ALIGNMENTS = List.of(
        new CodeStyleChoice<>(
            JsonPropertyAlignment.DO_NOT_ALIGN,
            "do_not_align",
            JsonLocalize.formatterAlignPropertiesNone(),
            List.of("0")
        ),
        new CodeStyleChoice<>(
            JsonPropertyAlignment.ALIGN_ON_VALUE,
            "align_on_value",
            JsonLocalize.formatterAlignPropertiesOnValue(),
            List.of("1")
        ),
        new CodeStyleChoice<>(
            JsonPropertyAlignment.ALIGN_ON_COLON,
            "align_on_colon",
            JsonLocalize.formatterAlignPropertiesOnColon(),
            List.of("2")
        )
    );

    public static final CodeStyleProperty<JsonPropertyAlignment> PROPERTY_ALIGNMENT = GROUP.choice("PROPERTY_ALIGNMENT", ALIGNMENTS)
        .title(JsonLocalize.formatterAlignPropertiesCaption())
        .section(JsonLocalize.formatterObjectsLabel())
        .build();

    private JsonCodeStyle() {
    }
}
