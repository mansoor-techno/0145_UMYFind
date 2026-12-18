package id.ac.umy.umyfind

import android.app.Application
import id.ac.umy.umyfind.data.AppContainer

class UMYFindApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
