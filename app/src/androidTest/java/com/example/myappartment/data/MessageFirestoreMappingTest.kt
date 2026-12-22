package com.example.myappartment.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.firebase.firestore.util.CustomClassMapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MessageFirestoreMappingTest {
    @Test
    fun readStateUsesTheStoredIsReadField() {
        assertEquals(true, messageFrom(mapOf("isRead" to true)).isRead)
        assertEquals(false, messageFrom(mapOf("isRead" to false)).isRead)
        assertNull(messageFrom(mapOf("isRead" to null)).isRead)
        assertEquals(false, messageFrom(emptyMap()).isRead)
    }

    @Test
    fun firestoreSerializationUsesTheSameReadFieldAsMessageWrites() {
        val serialized = CustomClassMapper.convertToPlainJavaTypes(Message(isRead = true))
        assertEquals(true, (serialized as Map<*, *>)["isRead"])
    }

    private fun messageFrom(fields: Map<String, Any?>): Message =
        CustomClassMapper.convertToCustomClass(fields, Message::class.java, null)
}
