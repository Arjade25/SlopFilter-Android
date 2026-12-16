package io.github.arjade25.slopfilter

import android.app.Application
import io.github.arjade25.slopfilter.data.RulesRepository
import io.github.arjade25.slopfilter.data.SlopDatabase

class SlopFilterApp : Application() {
    lateinit var repository: RulesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = RulesRepository(this, SlopDatabase.create(this).rulesDao())
    }
}
