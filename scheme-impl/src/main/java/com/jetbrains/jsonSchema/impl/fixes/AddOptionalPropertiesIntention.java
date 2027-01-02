// Copyright 2000-2025 JetBrains s.r.o. and contributors. Use of this source code is governed by the Apache 2.0 license.
/*
 * Copyright 2013-2026 consulo.io
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.jetbrains.jsonSchema.impl.fixes;

import com.intellij.json.JsonFileType;
import com.intellij.json.JsonLanguage;
import com.intellij.json.psi.JsonObject;
import com.jetbrains.jsonSchema.JsonValidationError.MissingMultiplePropsIssueData;
import com.jetbrains.jsonSchema.extension.JsonSchemaQuickFixSuppressor;
import com.jetbrains.jsonSchema.internal.JsonCachedValues;
import com.jetbrains.jsonSchema.walker.JsonLikeSyntaxAdapter;
import com.jetbrains.jsonSchema.walker.JsonOriginalPsiWalker;
import consulo.annotation.access.RequiredReadAction;
import consulo.annotation.access.RequiredWriteAction;
import consulo.annotation.component.ExtensionImpl;
import consulo.application.Application;
import consulo.codeEditor.Editor;
import consulo.json.localize.JsonLocalize;
import consulo.language.Language;
import consulo.language.codeStyle.CodeStyleManager;
import consulo.language.editor.intention.ElementIntentionTool;
import consulo.language.editor.intention.IntentionContext;
import consulo.language.editor.intention.IntentionExample;
import consulo.language.psi.PsiElement;
import consulo.language.psi.PsiFile;
import consulo.language.psi.SmartPointerManager;
import consulo.language.psi.util.PsiTreeUtil;
import consulo.localize.LocalizeValue;
import consulo.project.Project;
import consulo.util.lang.ref.SimpleReference;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Set;

@ExtensionImpl
public class AddOptionalPropertiesIntention extends ElementIntentionTool {
    @Override
    public String getId() {
        return "json.AddOptionalPropertiesIntention";
    }

    @Override
    public Language getLanguage() {
        return JsonLanguage.INSTANCE;
    }

    @Override
    public LocalizeValue[] getGroupPath() {
        return new LocalizeValue[0];
    }

    @Override
    public LocalizeValue getDescription() {
        return JsonLocalize.intentionAddOptionalPropertiesDescription();
    }

    @Override
    public List<IntentionExample> getExamples() {
        return List.of(new IntentionExample(
            JsonFileType.INSTANCE,
            JsonLocalize.intentionAddOptionalPropertiesBefore(),
            JsonLocalize.intentionAddOptionalPropertiesAfter()
        ));
    }

    @Override
    public LocalizeValue getName() {
        return JsonLocalize.intentionAddNotRequiredPropertiesText();
    }

    @Override
    @RequiredReadAction
    protected @Nullable LocalizeValue getFixName(IntentionContext context, PsiElement element) {
        Project project = context.project();
        Editor editor = context.editor();
        if (editor == null) {
            return null;
        }
        PsiElement obj = findContainingObjectNode(editor, element);
        if (obj == null) {
            return null;
        }
        PsiFile file = Objects.requireNonNull(element.getContainingFile());
        if (Application.get().getExtensionPoint(JsonSchemaQuickFixSuppressor.class).anyMatchSafe(
            it -> it.shouldSuppressFix(file, AddOptionalPropertiesIntention.class)
        )) {
            return null;
        }
        if (!JsonCachedValues.hasComputedSchemaObjectForFile(Objects.requireNonNull(obj.getContainingFile()))) {
            return null;
        }

        JsonSchemaPropertiesInfo info = MissingOptionalPropertiesSearch.collectMissingPropertiesFromSchema(
            SmartPointerManager.createPointer(obj),
            project
        );
        MissingMultiplePropsIssueData missing = info == null ? null : info.getMissingKnownProperties();
        return missing != null && !missing.myMissingPropertyIssues.isEmpty() ? getName() : null;
    }

    @Override
    @RequiredWriteAction
    protected void applyFix(IntentionContext context, PsiElement element) {
        Project project = context.project();
        Editor editor = context.editor();
        if (editor == null) {
            return;
        }
        PsiElement objCopy = findContainingObjectNode(editor, element);
        if (objCopy == null) {
            return;
        }
        PsiElement physObj = findPhysicalObjectNode(editor, element);
        if (physObj == null) {
            return;
        }

        JsonSchemaPropertiesInfo info = MissingOptionalPropertiesSearch.collectMissingPropertiesFromSchema(
            SmartPointerManager.createPointer(physObj),
            project
        );
        if (info == null) {
            return;
        }
        MissingMultiplePropsIssueData missing = info.getMissingKnownProperties();

        new AddMissingPropertyFix(missing, getSyntaxAdapter(project)).performFixInner(objCopy, SimpleReference.create());

        CodeStyleManager.getInstance(project).reformatText(objCopy.getContainingFile(), Set.of(objCopy.getTextRange()));
    }

    protected JsonLikeSyntaxAdapter getSyntaxAdapter(Project project) {
        return JsonOriginalPsiWalker.INSTANCE.getSyntaxAdapter(project);
    }

    @RequiredReadAction
    protected @Nullable PsiElement findPhysicalObjectNode(Editor editor, PsiElement element) {
        PsiElement physLeaf = findLeaf(editor, Objects.requireNonNull(element.getContainingFile()));
        if (physLeaf == null) {
            return null;
        }
        return PsiTreeUtil.getParentOfType(physLeaf, JsonObject.class);
    }

    @RequiredReadAction
    protected @Nullable PsiElement findContainingObjectNode(Editor editor, PsiElement element) {
        JsonObject containingObject = PsiTreeUtil.getParentOfType(element, JsonObject.class);
        if (containingObject != null) {
            return containingObject;
        }
        return PsiTreeUtil.getParentOfType(findLeaf(editor, Objects.requireNonNull(element.getContainingFile())), JsonObject.class);
    }

    @RequiredReadAction
    private static @Nullable PsiElement findLeaf(Editor editor, PsiFile file) {
        return file.findElementAt(editor.getCaretModel().getOffset());
    }
}
