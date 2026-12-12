package com.example.data

import com.example.model.EmotionQuestion
import com.example.model.EmotionType

object QuestionBank {

    val allQuestions: List<EmotionQuestion> = listOf(
        // ÜZGÜN (6)
        EmotionQuestion(1, "Ahmet kalemini kaybetti.", EmotionType.UZGUN),
        EmotionQuestion(2, "Efe'nin en sevdiği oyuncağı yere düşüp kırıldı.", EmotionType.UZGUN),
        EmotionQuestion(3, "Yağmur yağdığı için Deniz parkta oyun oynayamadı.", EmotionType.UZGUN),
        EmotionQuestion(4, "Beren yakın arkadaşı başka bir şehre taşındığı için ağlıyor.", EmotionType.UZGUN),
        EmotionQuestion(5, "Yusuf dondurmasını elinden düşürünce gözleri doldu.", EmotionType.UZGUN),
        EmotionQuestion(6, "Mina hasta olduğu için arkadaşının doğum gününe gidemedi.", EmotionType.UZGUN),

        // MUTLU (6)
        EmotionQuestion(7, "Elif, doğum gününde en çok istediği bisikleti hediye aldı.", EmotionType.MUTLU),
        EmotionQuestion(8, "Kerem okuldan eve gelince en sevdiği kurabiyenin piştiğini gördü.", EmotionType.MUTLU),
        EmotionQuestion(9, "Zeynep resim yarışmasında birinci olduğunu öğrendi.", EmotionType.MUTLU),
        EmotionQuestion(10, "Ali uzun zamandır görmediği kuzeniyle parkta buluştu.", EmotionType.MUTLU),
        EmotionQuestion(11, "Defne ailesiyle birlikte tatile gideceği için gülüp zıplıyor.", EmotionType.MUTLU),
        EmotionQuestion(12, "Poyraz öğretmeninden kocaman bir yıldız çıkartması aldı.", EmotionType.MUTLU),

        // HUZURLU (6)
        EmotionQuestion(13, "Ayşe bahçedeki hamakta kuş seslerini dinleyerek dinleniyor.", EmotionType.HUZURLU),
        EmotionQuestion(14, "Mert yağmurlu bir günde sıcak battaniyesinin altında kitap okuyor.", EmotionType.HUZURLU),
        EmotionQuestion(15, "Selin kedisi kucağında mırıldarken pencereden gökyüzünü izliyor.", EmotionType.HUZURLU),
        EmotionQuestion(16, "Ece annesinin elini tutup sessiz ormanda yavaşça yürüyüş yapıyor.", EmotionType.HUZURLU),
        EmotionQuestion(17, "Can yumuşak yatağına uzanıp derin ve rahat bir nefes aldı.", EmotionType.HUZURLU),
        EmotionQuestion(18, "Lina deniz kenarında dalgaların hafif sesini dinleyerek gülümsüyor.", EmotionType.HUZURLU),

        // KORKMUŞ (6)
        EmotionQuestion(19, "Gece aniden gök gürleyince Arda yorganın altına saklandı.", EmotionType.KORKMUS),
        EmotionQuestion(20, "Elektrikler kesilip her yer karanlık olunca Öykü annesine sarıldı.", EmotionType.KORKMUS),
        EmotionQuestion(21, "Bahçeden aniden yüksek bir köpek havlaması gelince Emir yerinden sıçradı.", EmotionType.KORKMUS),
        EmotionQuestion(22, "Melis gördüğü kötü bir rüyadan kalbi hızlı çarparak uyandı.", EmotionType.KORKMUS),
        EmotionQuestion(23, "Tuna karanlık koridorda yürürken büyük bir gölge görünce irkildi.", EmotionType.KORKMUS),
        EmotionQuestion(24, "Kuzey yüksek kaydırağın tepesinden aşağıya bakınca geri çekildi.", EmotionType.KORKMUS),

        // KIZGIN (6)
        EmotionQuestion(25, "Kardeşi izin almadan Kaan'ın yaptığı kuleyi yıktı.", EmotionType.KIZGIN),
        EmotionQuestion(26, "Sırada beklerken birinin önüne geçmesi Burak'ın kaşlarını çattırdı.", EmotionType.KIZGIN),
        EmotionQuestion(27, "Cem ödevini özenle yaparken arkadaşı kağıdını bilerek buruşturdu.", EmotionType.KIZGIN),
        EmotionQuestion(28, "İpek oyunda haksızlık yapıldığını görünce ellerini sıktı ve bağırdı.", EmotionType.KIZGIN),
        EmotionQuestion(29, "Ozan tam gol atacakken rakibi ona bilerek çelme taktı.", EmotionType.KIZGIN),
        EmotionQuestion(30, "Duru defterini izinsiz karalayan arkadaşına çok öfkelendi.", EmotionType.KIZGIN)
    )

    /**
     * Builds a balanced 10-question session deck with 2 randomized questions from each
     * of the 5 emotion categories, shuffled into an unpredictable order.
     */
    fun buildBalancedSessionDeck(totalQuestions: Int = 10): List<EmotionQuestion> {
        val perEmotion = (totalQuestions / EmotionType.entries.size).coerceAtLeast(1)
        val picked = EmotionType.entries.flatMap { emotion ->
            allQuestions.filter { it.emotion == emotion }.shuffled().take(perEmotion)
        }.toMutableList()

        if (picked.size < totalQuestions) {
            val pickedIds = picked.map { it.id }.toSet()
            val extras = allQuestions.filterNot { it.id in pickedIds }
                .shuffled()
                .take(totalQuestions - picked.size)
            picked.addAll(extras)
        }

        return picked.shuffled().take(totalQuestions)
    }
}
