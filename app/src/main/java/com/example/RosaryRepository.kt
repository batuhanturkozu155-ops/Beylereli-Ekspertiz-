package com.example

object RosaryRepository {
    val items = listOf(
        RosaryItem(
            id = "kuka",
            name = "Kuka Tesbih",
            cat = "Ağaç / Organik",
            conf = "Yüksek",
            ok = true,
            alts = "Pelesenk • İşlemeli Kuka",
            tip = "Habbe gözeneklerini ve imame birleşimini yakın çekimle göstermek tanımı netleştirir.",
            summary = "Tropikal palmiye meyvesinin sert çekirdeğinden tornalanır; çekildikçe rengi koyulaşır ve parlaklık kazanır.",
            care = listOf(
                "Düzenli çekim yüzeyi korur ve parlatır.",
                "Kuru ve yumuşak pamuklu bezle silin.",
                "Bez kesede oda sıcaklığında saklayın."
            ),
            warn = listOf(
                "Kolonya, parfüm ve ıslak mendil temasından kaçının.",
                "Doğrudan güneş veya aşırı ısıda çatlayabilir."
            )
        ),
        RosaryItem(
            id = "deve",
            name = "Deve Kemiği Tesbih",
            cat = "Organik",
            conf = "Yüksek",
            ok = true,
            alts = "Manda Boynuzu • Kemik Görünümlü Reçine",
            tip = "Gün ışığında habbe dokusunu ve imame işçiliğini yakından çekin.",
            summary = "Doğal kemik dokusuna sahip, tok his veren ve kullanıldıkça kremden bal/sarı tonlara dönebilen malzemedir.",
            care = listOf(
                "Kuru yumuşak bezle nazikçe silin.",
                "Ani ısı ve nem değişimlerinden koruyun."
            ),
            warn = listOf(
                "Su, aşırı nem ve kimyasallardan uzak tutun.",
                "Sert zemine düşürmeyin; darbede kırılabilir."
            )
        ),
        RosaryItem(
            id = "gurcu",
            name = "Gürcü Oltusu",
            cat = "Doğal Taş",
            conf = "İkinci Fotoğraf Önerilir",
            ok = false,
            alts = "Erzurum Oltusu • Siyah Sıkma / Polimer",
            tip = "Erzurum oltusu ve siyah sıkma ayrımı için farklı ışık açısında yakın çekim ekleyin.",
            summary = "Siyah ve koyu tonlu tesbihlerde Erzurum oltusu ve siyah reçinelerle sık karışan koyu malzeme grubudur.",
            care = listOf(
                "Kuru mikrofiber bezle tozunu alın.",
                "Kutusunda veya yumuşak kesede saklayın."
            ),
            warn = listOf(
                "Tek fotoğraftan Erzurum oltusu veya siyah sıkma ile kesin ayrım zordur.",
                "Kimyasal parlatıcı kullanmayın; metal/anahtar ile aynı cepte taşımayın."
            )
        ),
        RosaryItem(
            id = "erzurum",
            name = "Erzurum Oltusu",
            cat = "Doğal Taş",
            conf = "İkinci Fotoğraf Önerilir",
            ok = false,
            alts = "Gürcü Oltusu • Siyah Sıkma",
            tip = "İmame ve habbe yüzeyini yakından çekip tekrar deneyin.",
            summary = "Hafifliği ve tok/kadifemsi dokusuyla bilinen geleneksel taş türlerinden biridir.",
            care = listOf(
                "Yalnızca kuru, yumuşak bezle temizleyin.",
                "Diğer sert taş ve metal eşyalardan ayrı tutun."
            ),
            warn = listOf(
                "Aşırı ısı, kimyasal ve sert darbelere karşı dikkatli kullanın.",
                "Nemli ortamlarda bırakmayın."
            )
        ),
        RosaryItem(
            id = "ates",
            name = "Ateş Kehribar",
            cat = "Kehribar / Reçine",
            conf = "İkinci Fotoğraf Önerilir",
            ok = false,
            alts = "Sıkma Kehribar • Katalin • Epoksi",
            tip = "Işık geçirgenliğini görmek için arka ışık önünde yeni bir kare çekin.",
            summary = "Şeffaf veya yarı şeffaf yapıda, ışık altında canlı renk geçişleri sunan popüler tesbih türüdür.",
            care = listOf(
                "Kuru veya çok hafif nemli yumuşak bezle silip kurulayın.",
                "Kapalı kutuda saklayın."
            ),
            warn = listOf(
                "Tek kareden katalin veya epoksi ile karışabilir.",
                "Alkol, aseton, parfüm ve yüksek ısıdan uzak tutun."
            )
        ),
        RosaryItem(
            id = "sikma",
            name = "Sıkma Kehribar / Katalin",
            cat = "Kehribar / Reçine",
            conf = "Orta",
            ok = false,
            alts = "Katalin • Ateş Kehribar • Beyrut Damla",
            tip = "Habbe içindeki hareleri ve imameyi yakından çekerek tekrar yükleyin.",
            summary = "Damarlı ve hareli yapısıyla bilinen, çekildikçe yüzey rengi derinleşen malzeme grubudur.",
            care = listOf(
                "Yumuşak bezle silin ve düzenli çekin.",
                "Kendi kesesinde saklayın."
            ),
            warn = listOf(
                "Sıkma kehribar ve katalin görünüm olarak çok yakındır.",
                "Kimyasal temizleyici ve kolonya sürmeyin."
            )
        )
    )
}
