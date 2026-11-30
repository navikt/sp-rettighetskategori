package no.nav.helse.sykepenger.rettighetskategori

import no.nav.sykepenger.libs.logging.loggError
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

internal data class SpleisRettighetskategori(
    val id: UUID,
    val skjæringstidspunkt: LocalDate,
    val opprettet: Instant,
    val kilde: Kilde,
    val aktive: List<String>,
) {
    enum class Kilde { SPLEIS, INFOTRYGD }

    val harAktiveYrkesaktiviteter: Boolean
        get() = aktive.isNotEmpty()

    val hovedkategori: Hovedkategori
        get() =
            when (kilde) {
                Kilde.INFOTRYGD -> Hovedkategori.ARBEIDSTAKER
                Kilde.SPLEIS ->
                    checkNotNull(Hovedkategori.avgjør(aktive.map(::yrkesaktivitet).toSet())) {
                        "Rettighetskategori $id har yrkesaktivitetstypene $aktive, som ikke gir noen hovedkategori"
                    }
            }

    fun tilRettighetskategori(fødselsnummer: String) =
        Rettighetskategori.fraSpleis(
            id = id,
            fødselsnummer = fødselsnummer,
            skjæringstidspunkt = skjæringstidspunkt,
            hovedkategori = hovedkategori,
            vurderingstidspunkt = opprettet,
        )

    private fun yrkesaktivitet(yrkesaktivitetstype: String) =
        when (yrkesaktivitetstype) {
            "ARBEIDSTAKER" -> Yrkesaktivitet.Arbeidstaker
            "SELVSTENDIG" -> Yrkesaktivitet.SelvstendigNæringsdrivende
            else -> {
                val melding = "Rettighetskategori $id har yrkesaktivitetstypen $yrkesaktivitetstype, som ikke gir noen støttet hovedkategori"
                loggError(melding, "spleisRettighetskategori" to toString())
                error(melding)
            }
        }
}
