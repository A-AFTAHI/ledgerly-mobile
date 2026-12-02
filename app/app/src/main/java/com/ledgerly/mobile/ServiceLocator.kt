package com.ledgerly.mobile

import android.content.Context
import com.ledgerly.mobile.data.ApiClient
import com.ledgerly.mobile.data.ApiService
import com.ledgerly.mobile.data.Session

object ServiceLocator {
    lateinit var session: Session
        private set
    lateinit var api: ApiService
        private set

    fun init(context: Context) {
        session = Session(context.applicationContext)
        api = ApiClient.create(session)
    }
}
