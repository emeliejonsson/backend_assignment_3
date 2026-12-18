# Theater Booking

Built with Kotlin, Spring Boot, Thymeleaf, Spring Data Jpa(Hibernate) and
filebased H2-database.

## How to run

- From project root:
  ``mvn spring-boot:run``
- Create seats in the database:
  `http://localhost:8080/bootstrap`

## Test functionality

### Check availability

1. Open `http://localhost:8080/`
2. Check availability for a seat by choosing row and seat from drop down-menu
   and click **Check availability**. For example seat 20 row B.
3. Expected result: Text that says **Seat B20, $18(Best View) is available for
   booking.**

### Show all seats in one row

(Make sure to run /bootstrap first)

1. Open `http://localhost:8080/row/F`
2. Expected result: all seats on row F with number, price and description. {row}
   has to be a capital letter between A and O.

### Check database med H2 Console

1. Open `http://localhost:8080/h2-console`
2. Fill in:

- **JDBC URL:** jdbc:h2:file:./theater
- **User name:** sa
- **Password:** -

3. Click Connect and run:
   SELECT COUNT(*) FROM SEAT;
Expected result: 540
