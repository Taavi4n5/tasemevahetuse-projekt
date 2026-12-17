# Tasemevahetuse projekt

Demo koosneb kahest Spring Booti teenusest, ning ühest core moodulist, mida mõlemad tarbivad.

## Käivitamine

Vaja läheb JDK 25 ja Dockerit.
Käsud projekti kaustas:

```sh
./mvnw clean package
docker compose up -d --build
```

## E2E-testid

```sh
./mvnw -pl e2e-tests verify -Pe2e
```

Testid ootavad teenuste käivitumist kuni 30 sekundit. 6-st testist 5
testivad mõlemat teenust. Negatiivse koguse lükkab `order-service` kohe tagasi.

## Näited

Telli viis klaviatuuri:

```sh
curl -i http://localhost:8081/api/orders \
  -H 'Content-Type: application/json' \
  -H 'X-Correlation-ID: 123' \
  -d '{"productId":"1","quantity":5}'
```

Proovi muuta kogust (`quantity`). 1–4 toote puhul soodustust ei ole,
5–9 toote puhul on soodustus 10% ja alates 10 tootest 20%.

### Sama päring mõlema teenuse logides

```sh
docker compose logs -f
```

Otsi mõlema teenuse logidest `123`. Enne kui päring jõuab
kontrollerini, loeb filter päisest `X-Correlation-ID` päringu ID või loob selle ise.
`order-service` saadab sama ID edasi hinnateenusele. Päringu lõpus logib filter
ID ja vastuse HTTP koodi.
