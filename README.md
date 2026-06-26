# Wallet

EBANX Software Engineer Take-home assignment

## Design Decisions

### Accounts
- Account entity will not have a balance column, instead amount will always
be calculated at runtime to enforce always retrieving the right amount.
- Account id will not be auto generated but instead received from request payload.
- On handling account balance: whenever the query used to select the balance
by account id returns null it means there is no events for that id so far thus
the account doesn't exist since there are no chance of creating an account other
than the moment of the initial deposit creation.
- Changed initial approach of always calculating current balance before event processing, introduced balance column and now balance is refreshed every time new event is created.

### Events
- `DEPOSIT` and `WITHDRAW` are single account events whereas `TRANSFER`
events affect two accounts at once.
- A `correlation_id` column will act as a link between the two records that
must be inserted during a `TRANSFER` operation.
- Instead of saving amount always as positive and checking event type to
calculate balance (sum if `DEPOSIT` or `TRANSFER_IN` and subtract otherwise)
the amounts will be persisted with and without negative values, according to
event type.
- To keep consistency decided to return `PRECONDITION_FAILED-412` along with
`0` whenever balance is not enough for `TRANSFER` or `WITHDRAW` to be complete.

### Potential Improvements
- Introduce event processor for each event type, define common path between
different types.
- Intentionally didn't include any custom handler for `MethodArgumentNotValidException`
in order to retrieve detailed error response since I believe it would be
out of scope. Real-world APIs would surely have it.

## Running the project
Use Maven wrapper to run the application

### Mac/Linux
```bash
./mvnw spring-boot:run
```

### Windows
```cmd
mvnw.cmd spring-boot:run
```

## Request Samples

### Reset request
```bash
curl -X POST http://localhost:8080/reset
```

### Balance request
```bash
curl http://localhost:8080/balance?account_id=100
```

### Deposit request
```bash
curl -X POST http://localhost:8080/event -H "Content-Type: application/json" -d '{"type":"deposit", "destination":"100", "amount":10}'
```

### Withdraw request
```bash
curl -X POST http://localhost:8080/event -H "Content-Type: application/json" -d '{"type":"withdraw", "origin":"200", "amount":10}'
```

### Transfer
```bash
curl -X POST http://localhost:8080/event -H "Content-Type: application/json" -d '{"type":"transfer", "origin":"200",  "destination":"100", "amount":10}'
```
