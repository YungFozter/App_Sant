package com.example.detalle_sant.data

object DetailDraftStore {
    private val drafts = mutableMapOf<String, DetailDraft>()

    @Synchronized
    fun get(key: String): DetailDraft? {
        return drafts[key]
    }

    @Synchronized
    fun save(key: String, draft: DetailDraft) {
        drafts[key] = draft
    }

    @Synchronized
    fun clear(key: String) {
        drafts.remove(key)
    }
}
