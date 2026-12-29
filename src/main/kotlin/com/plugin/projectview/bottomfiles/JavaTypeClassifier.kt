package com.plugin.projectview.bottomfiles

import com.intellij.openapi.diagnostic.ControlFlowException
import com.intellij.openapi.project.DumbService
import com.intellij.openapi.project.IndexNotReadyException
import com.intellij.psi.CommonClassNames
import com.intellij.psi.PsiClass
import com.intellij.psi.PsiModifier
import com.intellij.psi.util.InheritanceUtil

/**
 * Fast, stub-backed classifier that categorizes Java [PsiClass] elements
 * according to their structural kind and modifiers.
 */
object JavaTypeClassifier {

    @JvmStatic
    fun classify(psiClass: PsiClass?): JavaTypeCategory {
        if (psiClass == null || !psiClass.isValid) {
            return JavaTypeCategory.CLASS
        }

        return try {
            classifyInternal(psiClass)
        } catch (_: IndexNotReadyException) {
            // During indexing / dumb mode, fall back safely to standard class
            JavaTypeCategory.CLASS
        } catch (t: Throwable) {
            if (t is ControlFlowException) throw t
            JavaTypeCategory.CLASS
        }
    }

    private fun classifyInternal(psiClass: PsiClass): JavaTypeCategory {
        // 1. Annotation (@interface)
        // Must be checked before isInterface because annotations are interfaces in the JVM
        if (psiClass.isAnnotationType) {
            return JavaTypeCategory.ANNOTATION
        }

        // 2. Enum
        // Must be checked before final/abstract modifier checks because enums are implicitly final/abstract
        if (psiClass.isEnum) {
            return JavaTypeCategory.ENUM
        }

        // 3. Record
        // Must be checked before final modifier checks because records are implicitly final
        if (psiClass.isRecord) {
            return JavaTypeCategory.RECORD
        }

        // 4. Interface
        if (psiClass.isInterface) {
            return JavaTypeCategory.INTERFACE
        }

        // 5. Exception / Throwable (checked before abstract/final so all exception classes group together)
        if (isExceptionClass(psiClass)) {
            return JavaTypeCategory.EXCEPTION
        }

        // 6. Abstract Class
        if (psiClass.hasModifierProperty(PsiModifier.ABSTRACT)) {
            return JavaTypeCategory.ABSTRACT_CLASS
        }

        // 7. Final Class
        if (psiClass.hasModifierProperty(PsiModifier.FINAL)) {
            return JavaTypeCategory.FINAL_CLASS
        }

        // 8. Regular concrete Class
        return JavaTypeCategory.CLASS
    }

    private fun isExceptionClass(psiClass: PsiClass): Boolean {
        if (psiClass.qualifiedName == CommonClassNames.JAVA_LANG_THROWABLE) {
            return true
        }

        // Fast-path: a Java class without an explicit `extends` clause only extends java.lang.Object
        val extendsTypes = psiClass.extendsListTypes
        if (extendsTypes.isEmpty()) {
            return false
        }

        if (DumbService.isDumb(psiClass.project)) {
            return extendsTypes.any { isExceptionSuperTypeName(it.className) }
        }

        return try {
            if (InheritanceUtil.isInheritor(psiClass, true, CommonClassNames.JAVA_LANG_THROWABLE)) {
                true
            } else {
                // Fallback when JDK / supertype cannot be resolved (e.g. unconfigured SDK)
                extendsTypes.any { isExceptionSuperTypeName(it.className) && it.resolve() == null }
            }
        } catch (_: IndexNotReadyException) {
            // Race condition if dumb mode started mid-check
            extendsTypes.any { isExceptionSuperTypeName(it.className) }
        }
    }

    @JvmStatic
    internal fun isExceptionSuperTypeName(name: String?): Boolean {
        if (name.isNullOrEmpty()) return false
        return name == "Throwable" ||
            name == "Exception" ||
            name == "RuntimeException" ||
            name == "Error" ||
            name.endsWith("Exception") ||
            name.endsWith("Error")
    }
}
