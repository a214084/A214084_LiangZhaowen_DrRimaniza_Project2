package com.example.a214084_liangzhaowen_drrimaniza_project2

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// ⭐️ [Project 2 - Cloud 支柱] Firebase Firestore 社区节水互助墙
// 作用：将用户节约的水量上传到云端，并实时监听所有用户的捐赠记录

data class CommunityItem(
    val id: String = "",
    val userName: String = "A214084",
    val amount: Int = 0,
    val message: String = ""
)

class CommunityFirestore(context: Context) {

    private val db: FirebaseFirestore? = try {
        FirebaseApp.initializeApp(context)
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        null
    }

    suspend fun donate(item: CommunityItem): Boolean {
        val firestore = db ?: return false
        return try {
            firestore.collection("community_saved_water").add(item)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun listenCommunity(): Flow<List<CommunityItem>> = callbackFlow {
        val firestore = db
        if (firestore == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val listener = firestore.collection("community_saved_water")
            .addSnapshotListener { snapshot, _ ->
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(CommunityItem::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }
}