# sp-rettighetskategori

Avgjør rettighetskategorien for et sykefraværstilfelle: om personen er arbeidstaker, selvstendig næringsdrivende eller begge deler. En selvstendig næringsdrivende kan i tillegg være jordbruker. Avgjørelsen bygger på søknadene for sykefraværstilfellet. Hver avgjørelse lagres og får en egen id, som Spleis og andre tjenester bruker for å slå opp kategorien senere.

## Hva appen gjør

- Svarer på behovet `Rettighetskategori` fra Spleis. Appen henter søknadene, avgjør kategorien og svarer med id-en og hovedkategorien. Gir nye søknader samme kategori som før, beholder avgjørelsen id-en sin.
- Svarer på behovet `RettighetskategoriResultat` med hovedkategorien og tilleggskategoriene for en id.
- Lar saksbehandleren se avgjørelsen i Speil. I dev kan saksbehandleren også legge til eller fjerne tilleggskategorien jordbruker. Det gir en ny avgjørelse, og appen forteller Spleis om endringen.
- Lar andre tjenester slå opp en avgjørelse uten saksbehandler.
- Lager avgjørelser for rettighetskategoriene Spleis satte før appen fantes, med data fra Spleis. Det skjer ved `person_avstemming` og når appen får spørsmål om en id den ikke kjenner.

Klarer ikke appen å avgjøre kategorien, svarer den ikke på behovet. Det skjer for eksempel når en søknad gjelder frilanser eller arbeidsledig, eller når Spedisjon ikke har søknaden.

## Integrasjoner

- **Mottar** behov fra Spleis og `person_avstemming` på rapiden.
- **Henter** søknadene fra Spedisjon, og eldre rettighetskategorier fra spleis-api.
- **Sender** løsninger på rapiden, og `rettighetskategori_endret` etter en manuell vurdering.
- **Svarer** på HTTP-kall:
  - Speil henter og endrer avgjørelser på vegne av saksbehandleren. Appen slår opp personen fra pseudo-id-en i Valkey og sjekker tilgangen til personen hos tilgangsmaskinen.
  - [sp-forsikring](https://github.com/navikt/sp-forsikring), sp-vilkarsproving og sp-sykepengegrunnlag henter avgjørelser med maskin-til-maskin-token.

## Bygg og test

```shell
./gradlew build -x addKtlintFormatGitPreCommitHook
```

## Moduler

- `sp-rettighetskategori`: selve appen.
- `migreringer`: Flyway-migreringer for databasen.
- `opprydding-dev`: sletter persondata i dev når det kommer `slett_person` på rapiden.

## Henvendelser

Spørsmål knyttet til koden eller prosjektet kan stilles som issues her på GitHub.

### For Nav-ansatte

Interne henvendelser kan sendes via Slack i
kanalen [#sykepenger-værsågod](https://nav-it.slack.com/archives/C019637N90X).

## Kode generert av GitHub Copilot

Dette repoet bruker GitHub Copilot til å generere kode.
