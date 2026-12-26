// Copyright 2000-2023 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
package com.intellij.json.impl.formatter;

import com.intellij.json.JsonFileType;
import com.intellij.json.JsonLanguage;
import consulo.annotation.component.ExtensionImpl;
import consulo.json.localize.JsonLocalize;
import consulo.language.Language;
import consulo.language.codeStyle.property.CodeStyleDescription;
import consulo.language.codeStyle.property.CodeStylePage;
import consulo.language.codeStyle.property.LanguageCodeStyleProvider;
import consulo.language.codeStyle.property.StandardCodeStyle;
import consulo.language.codeStyle.property.StandardCodeStylePages;
import consulo.language.codeStyle.property.StandardIndents;

/**
 * @author Mikhail Golubev
 */
@ExtensionImpl
public final class JsonCodeStyleProvider implements LanguageCodeStyleProvider {
    @Override
    public Language getLanguage() {
        return JsonLanguage.INSTANCE;
    }

    @Override
    public void describe(CodeStyleDescription description) {
        description.group(JsonCodeStyle.GROUP);

        description.indents(StandardIndents.SMART);

        CodeStylePage spaces = description.page(StandardCodeStylePages.SPACES);
        spaces.section(StandardCodeStyle.SPACE_WITHIN_BRACES.getSection())
            .add(StandardCodeStyle.SPACE_WITHIN_BRACES, JsonLocalize.formatterSpace_within_bracesLabel())
            .add(StandardCodeStyle.SPACE_WITHIN_BRACKETS);
        spaces.add(
            StandardCodeStyle.SPACE_BEFORE_COMMA,
            StandardCodeStyle.SPACE_AFTER_COMMA,
            JsonCodeStyle.SPACE_BEFORE_COLON,
            JsonCodeStyle.SPACE_AFTER_COLON
        );

        description.page(StandardCodeStylePages.BLANK_LINES)
            .add(StandardCodeStyle.KEEP_BLANK_LINES_IN_CODE);

        description.page(StandardCodeStylePages.WRAPPING)
            .sampleRightMargin(30)
            .add(
                StandardCodeStyle.RIGHT_MARGIN,
                StandardCodeStyle.WRAP_ON_TYPING,
                StandardCodeStyle.WRAP_LONG_LINES,
                StandardCodeStyle.KEEP_LINE_BREAKS,
                JsonCodeStyle.KEEP_TRAILING_COMMA,
                JsonCodeStyle.ARRAY_WRAPPING,
                JsonCodeStyle.OBJECT_WRAPPING,
                JsonCodeStyle.PROPERTY_ALIGNMENT
            );

        for (CodeStylePage page : description.getPages()) {
            page.sample(JsonLocalize.codestyleSample(), JsonFileType.INSTANCE);
        }
    }
}
