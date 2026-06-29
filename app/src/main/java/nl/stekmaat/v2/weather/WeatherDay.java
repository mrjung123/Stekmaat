package nl.stekmaat.v2.weather;

public class WeatherDay {
    public String dag;       // "Ma", "Di", etc.
    public String datum;     // volledige datum voor score
    public int weatherCode;
    public double tempMin;
    public double tempMax;
    public double windMax;
    public double neerslag;

    public String omschrijving() {
        if (weatherCode == 0) return "Helder";
        if (weatherCode <= 2) return "Licht bewolkt";
        if (weatherCode == 3) return "Bewolkt";
        if (weatherCode <= 49) return "Mist";
        if (weatherCode <= 59) return "Motregen";
        if (weatherCode <= 69) return "Regen";
        if (weatherCode <= 79) return "Sneeuw";
        if (weatherCode <= 82) return "Buien";
        if (weatherCode <= 99) return "Onweer";
        return "Onbekend";
    }

    public String emoji() {
        if (weatherCode == 0) return "☀️";
        if (weatherCode <= 2) return "⛅";
        if (weatherCode == 3) return "☁️";
        if (weatherCode <= 49) return "🌫️";
        if (weatherCode <= 69) return "🌧️";
        if (weatherCode <= 79) return "❄️";
        if (weatherCode <= 82) return "🌦️";
        if (weatherCode <= 99) return "⛈️";
        return "🌡️";
    }

    // Score 1-5 voor feeder vissen (hogere = beter)
    public int visScore() {
        int score = 3;
        // Temperatuur ideaal 12-20°C
        double avgTemp = (tempMin + tempMax) / 2;
        if (avgTemp >= 12 && avgTemp <= 20) score++;
        else if (avgTemp < 5 || avgTemp > 28) score--;
        // Wind
        if (windMax < 10) score++;
        else if (windMax > 25) score--;
        // Geen regen
        if (weatherCode >= 61 && weatherCode <= 82) score--;
        if (weatherCode == 0 || weatherCode <= 2) score++;
        return Math.max(1, Math.min(5, score));
    }
}

