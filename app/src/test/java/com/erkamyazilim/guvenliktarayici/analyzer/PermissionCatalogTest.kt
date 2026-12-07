package com.erkamyazilim.guvenliktarayici.analyzer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PermissionCatalogTest {

    @Test
    fun `known dangerous permission is flagged`() {
        val info = PermissionCatalog.describe("android.permission.READ_SMS")
        assertTrue(info.isDangerous)
        assertEquals("SMS okuma", info.displayName)
    }

    @Test
    fun `unknown permission is not dangerous and gets a readable name`() {
        val info = PermissionCatalog.describe("android.permission.VIBRATE")
        assertFalse(info.isDangerous)
        assertEquals("Vibrate", info.displayName)
    }
}
