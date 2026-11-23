package cat.bielmatias.compracompartida.data

import android.content.Context
import cat.bielmatias.compracompartida.BuildConfig
import cat.bielmatias.compracompartida.data.repository.AuthRepository
import cat.bielmatias.compracompartida.data.repository.CategoryRepository
import cat.bielmatias.compracompartida.data.repository.ListRepository
import cat.bielmatias.compracompartida.data.repository.SharingRepository
import cat.bielmatias.compracompartida.data.repository.ProductRepository
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings

class FirebaseContainer(context: Context) {
    private val app = if (BuildConfig.USE_EMULATORS) {
        val options = FirebaseOptions.Builder()
            .setProjectId("demo-compracompartida")
            .setApplicationId("1:1234567890:android:1234567890abcdef")
            .setApiKey("demo-emulator-only-api-key")
            .build()
        FirebaseApp.initializeApp(context, options, "local-emulator")
    } else {
        FirebaseApp.initializeApp(context)
            ?: error("Falta la configuració de Firebase. Consulta docs/PASSOS_PENDENTS_BIEL.md.")
    }

    val auth: FirebaseAuth = FirebaseAuth.getInstance(app)
    val db: FirebaseFirestore = FirebaseFirestore.getInstance(app)

    init {
        if (BuildConfig.USE_EMULATORS) {
            // Connecto els dos serveis al mateix emulador local.
            auth.useEmulator("10.0.2.2", 9099)
            db.useEmulator("10.0.2.2", 8080)
            db.firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
                .build()
        }
    }

    val authRepository = AuthRepository(auth, db)
    val listRepository = ListRepository(db)
    val categoryRepository = CategoryRepository(db)
    val productRepository = ProductRepository(db)
    val sharingRepository = SharingRepository(db)
}

