package com.plugin.projectview.bottomfiles

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class JavaTypeCategoryTest {

    @Test
    fun `test weight ordering strictly follows desired category hierarchy`() {
        val categories = listOf(
            JavaTypeCategory.PINNED_TOP,
            JavaTypeCategory.INTERFACE,
            JavaTypeCategory.ABSTRACT_CLASS,
            JavaTypeCategory.CLASS,
            JavaTypeCategory.FINAL_CLASS,
            JavaTypeCategory.OBJECT,
            JavaTypeCategory.RECORD,
            JavaTypeCategory.ENUM,
            JavaTypeCategory.ANNOTATION,
            JavaTypeCategory.EXCEPTION,
            JavaTypeCategory.KOTLIN_FILE,
            JavaTypeCategory.OTHER_FILE,
            JavaTypeCategory.BOTTOM_FILE
        )

        for (i in 0 until categories.size - 1) {
            val current = categories[i]
            val next = categories[i + 1]
            assertTrue(
                current.weight < next.weight,
                "Expected ${current.name} (weight ${current.weight}) to be < ${next.name} (weight ${next.weight})"
            )
        }
    }

    @Test
    fun `test sort prefix ordering strictly follows desired category hierarchy`() {
        val categories = listOf(
            JavaTypeCategory.PINNED_TOP,
            JavaTypeCategory.INTERFACE,
            JavaTypeCategory.ABSTRACT_CLASS,
            JavaTypeCategory.CLASS,
            JavaTypeCategory.FINAL_CLASS,
            JavaTypeCategory.OBJECT,
            JavaTypeCategory.RECORD,
            JavaTypeCategory.ENUM,
            JavaTypeCategory.ANNOTATION,
            JavaTypeCategory.EXCEPTION,
            JavaTypeCategory.KOTLIN_FILE,
            JavaTypeCategory.OTHER_FILE,
            JavaTypeCategory.BOTTOM_FILE
        )

        for (i in 0 until categories.size - 1) {
            val current = categories[i]
            val next = categories[i + 1]
            assertTrue(
                current.sortPrefix < next.sortPrefix,
                "Expected prefix '${current.sortPrefix}' to sort before '${next.sortPrefix}'"
            )
        }
    }

    @Test
    fun `test composite sort key groups pinned top, language types, exceptions, resources, and bottom files`() {
        val items = listOf(
            "${JavaTypeCategory.PINNED_TOP.sortPrefix}README.md",
            "${JavaTypeCategory.PINNED_TOP.sortPrefix}module-info.java",
            "${JavaTypeCategory.INTERFACE.sortPrefix}UserRepository",
            "${JavaTypeCategory.INTERFACE.sortPrefix}AuthService",
            "${JavaTypeCategory.ABSTRACT_CLASS.sortPrefix}BaseEntity",
            "${JavaTypeCategory.ABSTRACT_CLASS.sortPrefix}AbstractHandler",
            "${JavaTypeCategory.CLASS.sortPrefix}UserServiceImpl",
            "${JavaTypeCategory.CLASS.sortPrefix}ApplicationStartupListener",
            "${JavaTypeCategory.FINAL_CLASS.sortPrefix}SystemConstants",
            "${JavaTypeCategory.OBJECT.sortPrefix}AppConfig",
            "${JavaTypeCategory.OBJECT.sortPrefix}NetworkConstants",
            "${JavaTypeCategory.RECORD.sortPrefix}UserResponse",
            "${JavaTypeCategory.RECORD.sortPrefix}CreateUserRequest",
            "${JavaTypeCategory.ENUM.sortPrefix}UserRole",
            "${JavaTypeCategory.ENUM.sortPrefix}AccountStatus",
            "${JavaTypeCategory.ANNOTATION.sortPrefix}Transactional",
            "${JavaTypeCategory.ANNOTATION.sortPrefix}Audited",
            "${JavaTypeCategory.EXCEPTION.sortPrefix}UserNotFoundException",
            "${JavaTypeCategory.EXCEPTION.sortPrefix}InvalidTokenException",
            "${JavaTypeCategory.KOTLIN_FILE.sortPrefix}Utils.kt",
            "${JavaTypeCategory.KOTLIN_FILE.sortPrefix}Extensions.kt",
            "${JavaTypeCategory.OTHER_FILE.sortPrefix}SQL_schema.sql",
            "${JavaTypeCategory.OTHER_FILE.sortPrefix}PROPERTIES_datasource.properties",
            "${JavaTypeCategory.OTHER_FILE.sortPrefix}PROPERTIES_application.properties",
            "${JavaTypeCategory.OTHER_FILE.sortPrefix}JSON_openapi.json",
            "${JavaTypeCategory.BOTTOM_FILE.sortPrefix}package-info.java"
        )

        val sorted = items.sorted()

        val expectedOrder = listOf(
            // 1. Pinned Top Files (sorted A-Z)
            "${JavaTypeCategory.PINNED_TOP.sortPrefix}README.md",
            "${JavaTypeCategory.PINNED_TOP.sortPrefix}module-info.java",

            // 2. Interfaces (sorted A-Z)
            "${JavaTypeCategory.INTERFACE.sortPrefix}AuthService",
            "${JavaTypeCategory.INTERFACE.sortPrefix}UserRepository",

            // 3. Abstract Classes (sorted A-Z)
            "${JavaTypeCategory.ABSTRACT_CLASS.sortPrefix}AbstractHandler",
            "${JavaTypeCategory.ABSTRACT_CLASS.sortPrefix}BaseEntity",

            // 4. Classes (sorted A-Z)
            "${JavaTypeCategory.CLASS.sortPrefix}ApplicationStartupListener",
            "${JavaTypeCategory.CLASS.sortPrefix}UserServiceImpl",

            // 5. Final Classes (sorted A-Z)
            "${JavaTypeCategory.FINAL_CLASS.sortPrefix}SystemConstants",

            // 6. Objects (Kotlin singleton objects, sorted A-Z)
            "${JavaTypeCategory.OBJECT.sortPrefix}AppConfig",
            "${JavaTypeCategory.OBJECT.sortPrefix}NetworkConstants",

            // 7. Records (sorted A-Z)
            "${JavaTypeCategory.RECORD.sortPrefix}CreateUserRequest",
            "${JavaTypeCategory.RECORD.sortPrefix}UserResponse",

            // 8. Enums (sorted A-Z)
            "${JavaTypeCategory.ENUM.sortPrefix}AccountStatus",
            "${JavaTypeCategory.ENUM.sortPrefix}UserRole",

            // 9. Annotations (sorted A-Z)
            "${JavaTypeCategory.ANNOTATION.sortPrefix}Audited",
            "${JavaTypeCategory.ANNOTATION.sortPrefix}Transactional",

            // 10. Exceptions (sorted A-Z, separated from normal classes)
            "${JavaTypeCategory.EXCEPTION.sortPrefix}InvalidTokenException",
            "${JavaTypeCategory.EXCEPTION.sortPrefix}UserNotFoundException",

            // 11. Kotlin Files (top-level functions/properties, sorted A-Z)
            "${JavaTypeCategory.KOTLIN_FILE.sortPrefix}Extensions.kt",
            "${JavaTypeCategory.KOTLIN_FILE.sortPrefix}Utils.kt",

            // 12. Other Files (grouped by extension, sorted A-Z)
            "${JavaTypeCategory.OTHER_FILE.sortPrefix}JSON_openapi.json",
            "${JavaTypeCategory.OTHER_FILE.sortPrefix}PROPERTIES_application.properties",
            "${JavaTypeCategory.OTHER_FILE.sortPrefix}PROPERTIES_datasource.properties",
            "${JavaTypeCategory.OTHER_FILE.sortPrefix}SQL_schema.sql",

            // 13. Bottom Files (strictly at the bottom)
            "${JavaTypeCategory.BOTTOM_FILE.sortPrefix}package-info.java"
        )

        assertEquals(expectedOrder, sorted)
    }

    @Test
    fun `test exception supertype name detection for fallback classification`() {
        assertTrue(JavaTypeClassifier.isExceptionSuperTypeName("Throwable"))
        assertTrue(JavaTypeClassifier.isExceptionSuperTypeName("Exception"))
        assertTrue(JavaTypeClassifier.isExceptionSuperTypeName("RuntimeException"))
        assertTrue(JavaTypeClassifier.isExceptionSuperTypeName("Error"))
        assertTrue(JavaTypeClassifier.isExceptionSuperTypeName("IllegalArgumentException"))
        assertTrue(JavaTypeClassifier.isExceptionSuperTypeName("DomainException"))
        assertTrue(JavaTypeClassifier.isExceptionSuperTypeName("FatalError"))

        assertFalse(JavaTypeClassifier.isExceptionSuperTypeName(null))
        assertFalse(JavaTypeClassifier.isExceptionSuperTypeName(""))
        assertFalse(JavaTypeClassifier.isExceptionSuperTypeName("Object"))
        assertFalse(JavaTypeClassifier.isExceptionSuperTypeName("BaseEntity"))
        assertFalse(JavaTypeClassifier.isExceptionSuperTypeName("ExceptionHandler"))
    }

    @Test
    fun `test package-info is strictly sorted at the very bottom after all types and extensions`() {
        val packageInfoKey = "${JavaTypeCategory.BOTTOM_FILE.sortPrefix}package-info.java"

        val sampleKeys = listOf(
            "${JavaTypeCategory.PINNED_TOP.sortPrefix}README.md",
            "${JavaTypeCategory.INTERFACE.sortPrefix}ZZZ_Interface",
            "${JavaTypeCategory.CLASS.sortPrefix}ZZZ_Class",
            "${JavaTypeCategory.OBJECT.sortPrefix}ZZZ_Object",
            "${JavaTypeCategory.RECORD.sortPrefix}ZZZ_Record",
            "${JavaTypeCategory.ENUM.sortPrefix}ZZZ_Enum",
            "${JavaTypeCategory.ANNOTATION.sortPrefix}ZZZ_Annotation",
            "${JavaTypeCategory.EXCEPTION.sortPrefix}ZZZ_Exception",
            "${JavaTypeCategory.KOTLIN_FILE.sortPrefix}zzz_utils.kt",
            "${JavaTypeCategory.OTHER_FILE.sortPrefix}ZZZ_other.zzz"
        )

        for (key in sampleKeys) {
            assertTrue(
                packageInfoKey > key,
                "Bottom file '$packageInfoKey' must sort after '$key'"
            )
        }
    }
}
