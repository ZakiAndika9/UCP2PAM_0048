package com.example.ucp2pam.ui

import com.example.ucp2pam.R
import com.example.ucp2pam.data.Hewan
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

internal data class AnimalErrors(
    val name: Int? = null, val type: Int? = null, val birth: Int? = null,
    val price: Int? = null, val status: Int? = null, val id: Int? = null
) {
    val valid get() = listOf(name, type, birth, price, status, id).all { it == null }
}

internal object AnimalValidation {
    fun check(name: String, type: String, birth: String?, price: String, status: String,
              id: Int = 0, creating: Boolean = true): AnimalErrors {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }
        val position = ParsePosition(0)
        val date = birth?.let { format.parse(it, position) }
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.time
        val validDate = birth != null && Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}").matches(birth) &&
            date != null && position.index == birth.length && birth.substring(0, 4).toInt() >= 1000 && !date.after(today)
        val amount = price.toLongOrNull()
        return AnimalErrors(
            name = if (name.trim().length in 1..255) null else R.string.error_animal_name,
            type = if (type.trim().length in 1..255) null else R.string.error_animal_type,
            birth = if (validDate) null else R.string.error_animal_birth,
            price = if (Regex("[0-9]+").matches(price) && amount != null && amount in 1..Int.MAX_VALUE.toLong()) null else R.string.error_animal_price,
            status = if (status in listOf("tersedia", "terjual")) null else R.string.error_animal_status,
            id = if (creating || id > 0) null else R.string.error_not_found
        )
    }

    fun check(animal: Hewan, creating: Boolean = true) = check(animal.nama, animal.jenis,
        animal.tanggalLahir, animal.harga.toString(), animal.status, animal.id, creating)
}
