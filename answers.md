# Del 1

<ol>
<li>MainController och Spring MVC</li>
<ol>
<li>MainController är applikationens port till webben. Den tar emot HTTP-requests, bestämmer vilken vy som visas och samordnar mellan applikationens olika delar: <li>Controllern lägger data i model med addAttribute. Model för över data fårn controllern till vyn.</li><li>Controllern returnerar vynamnet, ex seatBooking och Spring renderar seatBooking.html. Thymeleaf läser bean ur modellen (th:object="${bean}") och visar result med *{result}.</li><li>Applikationens logik ligger i services, controllern får logiken genom att anropa services, exempelvis: controllern TheaterService med find() och BookingService med isSeatAvailable(). </li>
<li>När en användare skickar formuläret så skickar webbläsaren en POST till /checkAvailability med valt nummer och rad. Formuläret binds av Spring till en CheckAvailabilityBackingBean och controllern anropar theaterService.find(num, row) för att få Seat-objektet. bookingService.isSeatAvailable kontrollerar sedan om platsen är ledig, och resultattexten sätts i bean.result som sedan läggs till i modellen. Controllern returnerar sedan seatBooking och Thymeleaf visar sidan med resultatet.</li>
</ol>

<br>
<li>Kotlin jämfört med Java</li>
<ol>
<li>Med Kotlins typsystem har man nullsäkerhet. Systemet skiljer på Seat och Seat? så att NullPointerException fångas redan vid kompilering. Kotlin kräver mindre kod - där Java behöver getters, setters och konstruktorer så räcker det i Kotlin med exempelvis: <br> var selectedSeatNum: Int = 0 i CheckAvailabilityBackingBean och getters/setters genereras som Thymeleaf behöver för th:field. Att injicera konstruktorer går på en rad, som exempelvis class MainController(private val theaterService, ...) deklarerar fält, konstruktor och injektion i ett.</li>
</ol>
</ol>

# Del 2

<ol>
<li>Seat och SeatRepository</li>
<ol><li>
Seat är en @Entity, det vill säga en klass som motsvarar tabellen seat i databasen. SeatRepository är ett gränssnitt som ärver från JpaRepository som ger metoder för att spara, hämta och ta bort platser utan att man behöver skriva någon implementation. 
</li>
<li>Hibernate är en JPA-implementation som Spring Data använder. Vid start av applikationen läser Hibernate entitetens annoteringar och skapar tabellen. När man anropar seatRepository.saveAll() skapar Spring Data en implementation av repositoryt, Hibernate omvandlar objekten till SQL och H2-databasen lagrar raderna.</li></ol>
<br>
<li>Nullsäkerhet i Kotlin och JPA</li>
<ol>
<li>En non-nullable variabel(exempelvis Int) kan aldrig vara null, en nullable (Int?) kan vara null och det kräver kompilatorn att man hanterar innan värdet används.</li>
<li>Ett ID kan vara nullable för att ett nytt objekt har inget ID förrän det sparats, eftersom att databasen genererar det. Innan save() anropats finns alltså inget värde.</li>
<li>Exempel på null-hantering:

    @PostMapping("/checkAvailability")
    fun checkAvailability(@ModelAttribute("bean") bean: CheckAvailabilityBackingBean, model: Model): String {
        val seat = theaterService.find(bean.selectedSeatNum, bean.selectedSeatRow)
        bean.result = when {
            seat == null -> "Seat ${bean.selectedSeatNum}${bean.selectedSeatRow} not found."
            bookingService.isSeatAvailable(seat) -> "$seat is available for booking."
            else -> "$seat is not available for booking."
        }
        model.addAttribute("bean", bean)
        return "seatBooking"
    }

Controllern kontrollerar seat == null innan seat används. Efter kontrollen vet Kotlin att seat inte är null.

</li>
</ol>
<br>
<li>Skapa initial data</li>
<ol>
<li>Information om platserna kommer från TheaterService. Servicens init-block skapar 15 rader x 36 platser, det vill säga 540 Seat-objekt, och theaterService.seats ger listan.</li>
<li>saveAll() tar en samling entiteter och sparar dom via save(). Nya objekt(id = null) blir INSERT i en transaktion.</li>
<li>Hibernate genererar en INSERT per plats, databasen skapar ID:n och Hibernate sätter dom på objekten. Transaktionen commitas och raderna läggs i filen theater.mv.db</li>
<li>homePage(model) lägger en tom CheckAvailabilityBackingBean i modellen och returnerar seatBooking så att användaren ser bokningsformuläret efter att platserna sparats.</li>
</ol>
<br>
<li>Hämta platser från databasen</li>
<ol>
<li>Metod i SeatRepository:<br>
fun findByRow(row: Char): List< Seat > </br>
Testa efter att /bootstrap körts: localhost:8080/row/B. Kommer visa alla platser på rad B.
</li>
<li>Spring Data tolkar metodnamnet vid uppstart, findBy anger att det är en sökning och Row matchas mot entitetens fält. Finns inget fält med det namnet kraschar applikationen vid start.</li></ol>
<br>
<li>Vanlig klass eller data class?</li>
<ol>
<li>En vanlig klass passar bättre för JPA-entiteter då det medför större kontroll över hur equals, hashcode och toString ska fungera. I en data class skapas dessa automatiskt utifrån alla fält, även Id. Till exempel med Seat som data class, när id får ett värde/sparas så ändras objektets hashCode och det "försvinner". En entitet behöver kunna vara föränderlig, vilket den tillåts vara i en vanlig klass, där ett nytt Seat har id = null. Efter att save() anropats får det ett Id. Data class är också som standard final, så Hibernate kan inte skapa proxyobjekt för lazy loading, som fungerar som låtsas-version av objektet som hämtar den riktiga datan först när den behövs. En entitet måste därför kunna ärvas, vilket den inte kan i en final data class. </li>
</ol>
<br>
<li>Databasgenererade ID:n</li>
<ol>
<li>@Id markerar ett fält som entitetens primärnyckel. @GeneratedValue anger att värdet inte sätts i koden utan genereras automatiskt av databasen eller Hibernate.</li>
<li>Ett ID får sitt värde när entiteten sparas, genom save(), saveAll/( eller vid persist/INSERT beroende på verktyg.</li>
<li>Ett nytt Seat har inget ID innan det sparats, så fältet måste kunna vara null(Long?). Med null som standardvärde kan man skapa en plats utan att ange något ID - Hibernate tolkar null som en ny ej sparad entitet och genererar ett ID vid INSERT.</li>
</ol>
</ol>
