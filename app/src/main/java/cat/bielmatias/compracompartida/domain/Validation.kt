package cat.bielmatias.compracompartida.domain

object Validation {
    fun name(value: String, maximum: Int, label: String): String {
        val clean = value.trim()
        require(clean.isNotEmpty()) { "Escriu $label." }
        require(clean.length <= maximum) { "El màxim és de $maximum caràcters." }
        require(clean.none { it.isISOControl() }) { "El nom ha d'estar en una sola línia." }
        return clean
    }

    fun email(value: String): String {
        val clean = value.trim()
        require(Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(clean)) {
            "Escriu un correu vàlid."
        }
        return clean
    }

    fun registrationPassword(value: String, confirmation: String) {
        require(value.length >= 6) { "La contrasenya ha de tenir almenys 6 caràcters." }
        require(value.length <= 4096) { "La contrasenya és massa llarga." }
        require(value == confirmation) { "Les contrasenyes no coincideixen." }
    }

    fun tags(values: List<String>): List<String> {
        val clean = values.map { name(it, 30, "una etiqueta") }.distinctBy { it.lowercase() }
        require(clean.size <= 5) { "Pots afegir fins a 5 etiquetes." }
        return clean
    }
}

