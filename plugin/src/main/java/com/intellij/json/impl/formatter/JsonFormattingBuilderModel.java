// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.json.impl.formatter;

import com.intellij.json.JsonLanguage;
import consulo.annotation.component.ExtensionImpl;
import consulo.language.Language;
import consulo.language.codeStyle.*;
import consulo.language.codeStyle.property.CodeStyleValues;
import consulo.language.codeStyle.property.StandardCodeStyle;
import jakarta.annotation.Nonnull;

import static com.intellij.json.JsonElementTypes.*;

@ExtensionImpl
public final class JsonFormattingBuilderModel implements FormattingModelBuilder {
    @Override
    public @Nonnull FormattingModel createModel(@Nonnull FormattingContext formattingContext) {
        CodeStyleSettings settings = formattingContext.getCodeStyleSettings();
        JsonFormatOptions options = JsonFormatOptions.of(settings.getValues(JsonLanguage.INSTANCE));
        SpacingBuilder spacingBuilder = createSpacingBuilder(settings);
        final JsonBlock block =
            new JsonBlock(null, formattingContext.getNode(), options, null, Indent.getSmartIndent(Indent.Type.CONTINUATION), null,
                spacingBuilder);
        return FormattingModelProvider.createFormattingModelForPsiFile(formattingContext.getContainingFile(), block, settings);
    }

    static @Nonnull SpacingBuilder createSpacingBuilder(CodeStyleSettings settings) {
        CodeStyleValues values = settings.getValues(JsonLanguage.INSTANCE);

        int spacesBeforeComma = values.get(StandardCodeStyle.SPACE_BEFORE_COMMA) ? 1 : 0;
        int spacesBeforeColon = values.get(JsonCodeStyle.SPACE_BEFORE_COLON) ? 1 : 0;
        int spacesAfterColon = values.get(JsonCodeStyle.SPACE_AFTER_COLON) ? 1 : 0;

        return new SpacingBuilder(settings, JsonLanguage.INSTANCE)
            .before(COLON).spacing(spacesBeforeColon, spacesBeforeColon, 0, false, 0)
            .after(COLON).spacing(spacesAfterColon, spacesAfterColon, 0, false, 0)
            .withinPair(L_BRACKET, R_BRACKET).spaceIf(values.get(StandardCodeStyle.SPACE_WITHIN_BRACKETS), true)
            .withinPair(L_CURLY, R_CURLY).spaceIf(values.get(StandardCodeStyle.SPACE_WITHIN_BRACES), true)
            .before(COMMA).spacing(spacesBeforeComma, spacesBeforeComma, 0, false, 0)
            .after(COMMA).spaceIf(values.get(StandardCodeStyle.SPACE_AFTER_COMMA));
    }

    @Nonnull
    @Override
    public Language getLanguage() {
        return JsonLanguage.INSTANCE;
    }
}
