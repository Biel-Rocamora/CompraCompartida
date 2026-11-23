package cat.bielmatias.compracompartida.domain

object Validation {

    // Validem que el nom sigui correcte
    fun name(value: String, maximum: Int, label: String): String {
        val clean = value.trim()

        require(clean.isNotEmpty()) {
            "Escriu $label."
        }

        require(clean.length <= maximum) {
            "El màxim és de $maximum caràcters."
        }

        require(clean.none { it.isISOControl() }) {
            "El nom ha d'estar en una sola línia."
        }

        return clean
    }

    // Validem el correu electrònic
    fun email(value: String): String {
        val clean = value.trim()

        require(Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(clean)) {
            "Escriu un correu vàlid."
        }

        return clean
    }

    // Validem la contrasenya i la seva confirmació
    fun registrationPassword(value: String, confirmation: String) {

        require(value.length >= 6) {
            "La contrasenya ha de tenir almenys 6 caràcters."
        }

        require(value.length <= 4096) {
            "La contrasenya és massa llarga."
        }

        require(value == confirmation) {
            "Les contrasenyes no coincideixen."
        }
    }

    // Validem el codi d'usuari (UID)
    fun uid(value: String): String {

        // Comprovem que no contingui salts de línia
        // ni altres caràcters de control
        require(value.none { it.isISOControl() }) {
            "El codi d'usuari no pot contenir salts de línia ni caràcters de control."
        }

        // Eliminem els espais del principi i del final
        val clean = value.trim()

        // Comprovem que el UID compleixi les condicions
        require(
            clean.isNotEmpty() &&
                    clean.length <= 128 &&
                    '/' !in clean &&
                    clean.none { it.isWhitespace() }
        ) {
            "El codi d'usuari ha de tenir entre 1 i 128 caràcters i no pot contenir espais ni '/'."
        }

        return clean
    }

    // Validem les etiquetes dels productes
    fun tags(values: List<String>): List<String> {

        // Netegem els espais i eliminem les etiquetes duplicades
        val clean = values.map {
            name(it, 30, "una etiqueta")
        }.distinctBy {
            it.lowercase()
        }

        // Comprovem que no hi hagi més de 5 etiquetes
        require(clean.size <= 5) {
            "Pots afegir fins a 5 etiquetes."
        }

        return clean
    }
}