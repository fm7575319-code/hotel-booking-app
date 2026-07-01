package com.example.data

import com.example.R
import com.example.models.Hotel

/**
 * Data tiruan untuk 10 hotel mewah di Indonesia.
 * Setiap hotel memiliki ID, nama, lokasi, harga, rating, deskripsi, gambar, dan kategori.
 */
object HotelData {
    val luxuryHotels = listOf(
        Hotel(
            id = 1,
            name = "The Ritz-Carlton, Bali",
            location = "Nusa Dua, Bali",
            price = 4500000.0,
            rating = 4.9,
            description = "Menawarkan pemandangan Samudra Hindia yang menakjubkan, The Ritz-Carlton, Bali adalah resor tepi pantai bintang 5 yang menggabungkan keramahan tropis dengan kemewahan kelas dunia. Resor ini menawarkan suite dan vila yang luas dengan kolam renang pribadi, spa pemenang penghargaan, dan akses langsung ke pantai berpasir putih.",
            imageResId = R.drawable.img_beach,
            category = "popular"
        ),
        Hotel(
            id = 2,
            name = "Amanjiwo",
            location = "Magelang, Jawa Tengah",
            price = 9500000.0,
            rating = 4.8,
            description = "Terletak di jantung budaya Jawa Tengah, Amanjiwo menghadap langsung ke Candi Borobudur yang megah. Resor mewah ini dirancang menyerupai candi Buddha abad ke-9 dengan suite berbentuk kubah dari batu kapur lokal. Nikmati ketenangan spiritual, kolam renang pribadi, dan makan malam mewah di bawah bintang-bintang.",
            imageResId = R.drawable.img_hotel1,
            category = "popular"
        ),
        Hotel(
            id = 3,
            name = "The St. Regis Jakarta",
            location = "Kuningan, Jakarta",
            price = 3800000.0,
            rating = 4.9,
            description = "Mendefinisikan ulang kemewahan perkotaan, The St. Regis Jakarta menawarkan akomodasi bintang 5 yang tiada tara di pusat kota Jakarta. Dengan layanan pelayan pribadi (Butler Service) 24 jam yang legendaris, restoran kelas atas, spa mewah, dan penthouse megah dengan pemandangan cakrawala kota metropolitan.",
            imageResId = R.drawable.img_hotel2,
            category = "popular"
        ),
        Hotel(
            id = 4,
            name = "Alila Villas Uluwatu",
            location = "Uluwatu, Bali",
            price = 12000000.0,
            rating = 4.9,
            description = "Berdiri megah di atas tebing Uluwatu yang spektakuler, Alila Villas menawarkan vila-vila ramah lingkungan dengan desain arsitektur modern yang memukau. Lengkap dengan kolam renang infinity pribadi yang menjorok ke laut, paviliun bersantai di tepi tebing, dan pemandangan matahari terbenam terbaik di Bali.",
            imageResId = R.drawable.img_beach,
            category = "recommended"
        ),
        Hotel(
            id = 5,
            name = "Mandapa, a Ritz-Carlton Reserve",
            location = "Ubud, Bali",
            price = 11000000.0,
            rating = 4.9,
            description = "Tersembunyi di sepanjang Sungai Ayung di Ubud, Mandapa adalah tempat perlindungan bagi jiwa. Resor eksklusif ini menawarkan vila-vila hutan tropis pribadi, sawah tradisional yang asri, kuil kuno di dalam resor, dan pengalaman bersantap organik 'Kubur' di tepi sungai yang magis.",
            imageResId = R.drawable.img_hotel1,
            category = "recommended"
        ),
        Hotel(
            id = 6,
            name = "Mulia Resort Nusa Dua",
            location = "Nusa Dua, Bali",
            price = 5200000.0,
            rating = 4.8,
            description = "Terkenal sebagai salah satu resor pantai terbaik di dunia, Mulia Resort menawarkan kemegahan tanpa batas di tepi pantai Nusa Dua. Kolam renang 'Oasis Beach Pool' yang ikonik dengan patung-patung raksasa menawarkan kenyamanan kelas atas lengkap dengan restoran prasmanan internasional legendaris.",
            imageResId = R.drawable.img_beach,
            category = "recommended"
        ),
        Hotel(
            id = 7,
            name = "Four Seasons Resort Bali at Sayan",
            location = "Ubud, Bali",
            price = 10500000.0,
            rating = 4.8,
            description = "Masuki jembatan gantung dramatis di atas lembah suci Ayung untuk menemukan Four Seasons Sayan. Terkenal sebagai salah satu resor terbaik di dunia, tempat ini menawarkan ketenangan spa penyembuhan chakra, vila tersembunyi dengan kolam renang infinity, dan pemandangan lembah tropis hijau subur.",
            imageResId = R.drawable.img_hotel1,
            category = "popular"
        ),
        Hotel(
            id = 8,
            name = "Plataran Borobudur Resort & Spa",
            location = "Magelang, Jawa Tengah",
            price = 3200000.0,
            rating = 4.7,
            description = "Terletak di tengah bukit Menoreh yang rimbun, Plataran Borobudur menawarkan vila-vila joglo tradisional yang mewah dengan kolam renang pribadi. Rasakan ketenangan pedesaan Jawa yang eksotis dengan spa premium, restoran kolonial, dan pemandangan candi Borobudur dari atas bukit.",
            imageResId = R.drawable.img_hotel2,
            category = "popular"
        ),
        Hotel(
            id = 9,
            name = "Nihi Sumba",
            location = "Sumba Barat, Nusa Tenggara Timur",
            price = 15000000.0,
            rating = 5.0,
            description = "Bukan sekadar hotel bintang 5, Nihi Sumba adalah petualangan liar yang dibalut kemewahan tertinggi. Terletak di pulau Sumba yang terpencil, resor ini menawarkan pantai pribadi yang liar, berselancar ombak legendaris 'Occy\\'s Left', spa safari tebing, dan interaksi mendalam dengan budaya lokal Sumba.",
            imageResId = R.drawable.img_beach,
            category = "recommended"
        ),
        Hotel(
            id = 10,
            name = "The Apurva Kempinski Bali",
            location = "Nusa Dua, Bali",
            price = 4800000.0,
            rating = 4.9,
            description = "The Apurva Kempinski Bali berdiri megah seperti teater terbuka di atas tebing Nusa Dua. Menampilkan arsitektur yang terinspirasi oleh candi Majapahit dan ukiran kayu jati Jawa kuno yang megah, resor ini memiliki restoran akuarium bawah laut pertama di Bali, kolam renang sepanjang 60 meter, dan kemewahan yang tiada banding.",
            imageResId = R.drawable.img_hotel1,
            category = "recommended"
        )
    )
}
