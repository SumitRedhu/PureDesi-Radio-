package com.example.data.model

object DefaultStations {
    val STATIONS: List<Station> = listOf(
        // Superfast, High-Availability Streams (MP3 128k / AAC)
        Station(
            id = "bollywood_gaane_purane",
            name = "Bollywood Gaane Purane",
            streamUrl = "https://stream.zeno.fm/6n6ewddtad0uv",
            language = "Hindi",
            category = "Retro",
            frequency = "Golden Era 128k",
            description = "Timeless vintage Hindi cinema songs, retro gems, and golden melody memories from Kishore, Rafi, and Lata."
        ),
        Station(
            id = "hits_of_bollywood",
            name = "Hits of Bollywood",
            streamUrl = "https://stream.zeno.fm/8ty8szwpwfeuv",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Top Hits 128k",
            description = "Non-stop trending Bollywood chartbusters, party anthems, and movie soundtracks."
        ),
        Station(
            id = "air_vividh_bharati",
            name = "AIR Vividh Bharati",
            streamUrl = "https://d1tmej9eu7kw5c.cloudfront.net/7b3a089ab67dcf3c/7b3a089ab67dcf3c.m3u8",
            language = "Hindi",
            category = "All India Radio",
            frequency = "National / 102.8 FM",
            description = "The iconic voice of India featuring Golden Era melodies, Ameen Sayani nostalgia, and classic cinema radio."
        ),
        Station(
            id = "air_fm_gold",
            name = "Hindi Gold Radio",
            streamUrl = "https://azuracast.vibesounds.in:8010/radio.mp3",
            language = "Hindi",
            category = "All India Radio",
            frequency = "Gold 128k Live",
            description = "Classic retro Hindi hits, evergreen melodies, ghazals, and timeless golden cinema tracks."
        ),
        Station(
            id = "mirchi_top_20",
            name = "Mirchi Top 20",
            streamUrl = "https://drive.uber.radio/uber/bollywoodnow/icecast.audio",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Top 20 Countdown",
            description = "The biggest 20 Hindi songs in India updated weekly with energetic RJ entertainment."
        ),
        Station(
            id = "radio_mirchi_hindi",
            name = "Radio Mirchi Hindi",
            streamUrl = "https://eu8.fastcast4u.com/proxy/clyedupq/stream",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Mirchi 98.3 FM",
            description = "Mirchi sunne wale always happy! Live Hindi hits, RJ talk, and trending music."
        ),
        Station(
            id = "big_927_fm",
            name = "BIG 92.7 FM Hits",
            streamUrl = "https://stream.zeno.fm/dbstwo3dvhhtv",
            language = "Hindi",
            category = "Bollywood",
            frequency = "92.7 FM Live",
            description = "Dhun Badal Ke Toh Dekho! Blockbuster Bollywood tracks and upbeat entertainment."
        ),
        Station(
            id = "hits_of_kishore_kumar",
            name = "Hits of Kishore Kumar",
            streamUrl = "https://stream.zeno.fm/pg6rqp8ztm0uv",
            language = "Hindi",
            category = "Retro",
            frequency = "Kishore Da 24x7",
            description = "Dedicated 24/7 stream celebrating the unmatched voice and comedy of Kishore Kumar."
        ),
        Station(
            id = "hits_of_lata_mangeshkar",
            name = "Hits of Lata Mangeshkar",
            streamUrl = "https://stream.zeno.fm/87xam8pf7tzuv",
            language = "Hindi",
            category = "Retro",
            frequency = "Nightingale of India",
            description = "Incomparable immortal melodies by Bharat Ratna Lata Mangeshkar."
        ),
        Station(
            id = "hits_of_mohammed_rafi",
            name = "Hits of Mohammed Rafi",
            streamUrl = "https://stream.zeno.fm/0zkr7x8ztm0uv",
            language = "Hindi",
            category = "Retro",
            frequency = "Rafi Sahab 24x7",
            description = "Soul-stirring romantic and soulful ghazals and film songs by Mohammed Rafi."
        ),
        Station(
            id = "goldy_evergreen",
            name = "Goldy Evergreen Classics",
            streamUrl = "https://stream.zeno.fm/n2fd0edh9k8uv",
            language = "Hindi",
            category = "Retro",
            frequency = "Evergreen AAC",
            description = "High quality nostalgic 60s, 70s, and 80s Bollywood melodies and acoustic classics."
        ),
        Station(
            id = "mirchi_love",
            name = "Mirchi Love Melodies",
            streamUrl = "https://drive.uber.radio/uber/bollywoodlove/icecast.audio",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Romantic Hits",
            description = "Soulful romantic Hindi ballads, heartfelt acoustics, and passionate love songs."
        ),
        Station(
            id = "radio_bollywood_90s",
            name = "Radio Bollywood 90s",
            streamUrl = "https://stream.zeno.fm/rm4i9pdex3cuv",
            language = "Hindi",
            category = "Retro",
            frequency = "90s Golden Era",
            description = "Kumar Sanu, Alka Yagnik, Udit Narayan, and AR Rahman 90s nostalgia."
        ),
        Station(
            id = "bombay_beats_radio",
            name = "Bombay Beats Radio",
            streamUrl = "https://strmreg.1.fm/bombaybeats_mobile_mp3",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Mumbai Beats",
            description = "Direct from Mumbai, the heartbeat of Indian cinema music."
        ),
        Station(
            id = "radio_bolly_fm",
            name = "Radio BollyFM HD",
            streamUrl = "http://stream.radiobollyfm.in:8201/hd",
            language = "Hindi",
            category = "Bollywood",
            frequency = "HD Digital",
            description = "Crystal clear HD Bollywood music stream broadcasting worldwide."
        ),
        Station(
            id = "fnf_fm_hindi",
            name = "Fnf.Fm Hindi",
            streamUrl = "http://192.99.8.192:5032/;stream",
            language = "Hindi",
            category = "Bollywood",
            frequency = "Live Desi Webcast",
            description = "Popular Hindi songs, retro chartbusters, and listener requests."
        ),

        // Regional Stations
        Station(
            id = "harman_radio_punjabi",
            name = "Harman Radio Punjabi",
            streamUrl = "http://harmanradio.net:8000/main_48.mp3",
            language = "Punjabi",
            category = "Regional",
            frequency = "Punjabi Folk & News",
            description = "Worldwide Punjabi radio broadcasting folk music, Virsa, talk, and daily news."
        ),
        Station(
            id = "air_telugu_hits",
            name = "Telugu Hits Live",
            streamUrl = "https://stream-151.zeno.fm/7kbt507d3qzuv",
            language = "Telugu",
            category = "Regional",
            frequency = "Tollywood 128k",
            description = "Tollywood blockbuster songs, Telugu movie melodies, and celebrity interviews."
        ),
        Station(
            id = "tori_telugu_one",
            name = "TORi Telugu One Radio",
            streamUrl = "http://173.203.133.187:9700/;stream/1",
            language = "Telugu",
            category = "Regional",
            frequency = "Global Telugu Live",
            description = "Prominent Telugu community radio station serving Telugu speakers globally."
        ),
        Station(
            id = "tamil_90s_melodies",
            name = "90s Tamil Melodies",
            streamUrl = "https://stream.zeno.fm/tqnws2eafwzuv.aac",
            language = "Tamil",
            category = "Regional",
            frequency = "Kollywood Gold",
            description = "Golden era of 90s Kollywood cinema including Ilayaraja and AR Rahman masterpieces."
        ),
        Station(
            id = "yesudas_malayalam_radio",
            name = "KJ Yesudas Malayalam Radio",
            streamUrl = "https://stream.zeno.fm/9x1sw687nf9uv",
            language = "Malayalam",
            category = "Regional",
            frequency = "Gana Gandharvan",
            description = "Timeless Malayalam classical and film melodies sung by Dr. K. J. Yesudas."
        ),
        Station(
            id = "radio_malayalam_986",
            name = "Radio Malayalam 98.6 FM",
            streamUrl = "https://stream.zeno.fm/512rbf1e3qzuv",
            language = "Malayalam",
            category = "Regional",
            frequency = "Kerala Hits",
            description = "High energy Mollywood hits, Kerala news, and lively morning talk."
        ),
        Station(
            id = "my_90s_bengali",
            name = "My 90s Bengali Radio",
            streamUrl = "http://stream.zeno.fm/2k6xfu1pvs8uv",
            language = "Bengali",
            category = "Regional",
            frequency = "Bangla Adhunik",
            description = "Nostalgic Bengali 90s film songs, Adhunik modern hits, and Rabindra Sangeet."
        ),

        // Devotional / Spiritual
        Station(
            id = "radio_sangam_krishna",
            name = "Radio Sangam Krishna Bhakti",
            streamUrl = "http://millenniumhits.out.airtime.pro:8000/millenniumhits_a",
            language = "Hindi",
            category = "Devotional",
            frequency = "Bhakti 24x7",
            description = "Peaceful Krishna Bhajans, Madhurashtakam, and devotional morning chanting."
        ),
        Station(
            id = "radio_sangam_shri_ram",
            name = "Radio Sangam Shri Ram Bhakti",
            streamUrl = "http://dard.out.airtime.pro:8000/dard_a",
            language = "Hindi",
            category = "Devotional",
            frequency = "Ramcharitmanas",
            description = "Ram Dhun, Hanuman Chalisa, and soothing morning Aartis."
        ),
        Station(
            id = "radio_sangam_shiva",
            name = "Radio Sangam Shiva Bhakti",
            streamUrl = "http://hot.out.airtime.pro:8000/hot_a",
            language = "Hindi",
            category = "Devotional",
            frequency = "Om Namah Shivaya",
            description = "Maha Mrityunjaya mantra, Shiv Tandav Stotram, and peaceful meditation music."
        )
    )

    val LANGUAGES: List<String> = listOf(
        "All",
        "Hindi",
        "Punjabi",
        "Tamil",
        "Telugu",
        "Malayalam",
        "Bengali"
    )

    val CATEGORIES: List<String> = listOf(
        "All",
        "All India Radio",
        "Bollywood",
        "Retro",
        "Regional",
        "Devotional",
        "Custom"
    )
}
