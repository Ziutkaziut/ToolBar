# Pasek

Aplikacja w Javie (Android Studio) prezentująca własny pasek `Toolbar`, menu opcji, ekran podrzędny „O aplikacji” ze strzałką powrotu oraz nawigację dolną `BottomNavigationView` przełączającą widoczność sekcji.

## Zrzuty ekranu

![Sekcja formularza z paskiem górnym i nawigacją dolną](screenshots/form.png)
![Sekcja ustawień](screenshots/settings.png)
![Ekran O aplikacji ze strzałką powrotu](screenshots/about.png)

## Pytania i odpowiedzi

### Co się stanie, jeśli w `menu_main.xml` zamienisz `app:showAsAction` na `android:showAsAction`?

Po zamianie `app:showAsAction` na `android:showAsAction` projekt kompiluje się bez błędu, ale pozycja z `ifRoom` (lub nawet `always`) nie pojawia się bezpośrednio na pasku `Toolbar` – wszystkie pozycje lądują pod trzema kropkami w menu rozwijanym. Wynika to z tego, że `Toolbar` pochodzi z biblioteki zgodności/Material i czyta atrybut `showAsAction` z przestrzeni nazw `app`, a nie standardowego `android`.

### Dlaczego ostatnia linia `onOptionsItemSelected` to `return super.onOptionsItemSelected(item)`, a nie `return false`?

Wywołanie `super.onOptionsItemSelected(item)` przekazuje nieobsłużone w danej aktywności zdarzenia kliknięcia pozycji menu dalej do klasy nadrzędnej (`AppCompatActivity`). Dzięki temu klasa bazowa może obsłużyć akcje systemowe – przede wszystkim strzałkę nawigacji w górę (`android.R.id.home`) na podstawie `android:parentActivityName` z `AndroidManifest.xml` (zamiast zwracać `false` i zatrzymywać domyślne zachowanie klasy nadrzędnej).


Zad. 3

### Dlaczego ustawienia znikają po zamknięciu aplikacji?

Stan przełączników (`SwitchMaterial`) jest przechowywany wyłącznie w pamięci operacyjnej (RAM) jako stan kontrolek widoku podczas działania procesu aplikacji. Po zamknięciu aktywności i zakończeniu procesu przez system pamięć ta jest zwalniana, a przy kolejnym uruchomieniu aplikacja tworzy nowe widoki i ustawia stan początkowy, ponieważ nie zapisuje jeszcze wartości w trwałej pamięci (np. `SharedPreferences` czy bazie danych).