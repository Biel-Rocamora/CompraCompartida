package cat.bielmatias.compracompartida

import android.app.Application
import cat.bielmatias.compracompartida.data.FirebaseContainer

class CompraApplication : Application() {
    val container: FirebaseContainer by lazy { FirebaseContainer(this) }
}

