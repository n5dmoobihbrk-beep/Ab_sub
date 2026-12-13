package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class ProductCategory(val labelAr: String) {
    ALL("الكل"),
    DESIGN("التصميم"),
    AI("الذكاء الاصطناعي"),
    BUNDLE("الباقات المجمعة")
}

enum class CurrencyMode(val symbol: String, val labelAr: String) {
    DZD("د.ج", "دينار جزائري"),
    USD("$", "دولار أمريكي")
}

data class PlanOption(
    val id: String,
    val titleAr: String,
    val durationLabelAr: String,
    val priceDzd: Int,
    val priceUsd: Double,
    val tagAr: String? = null
) {
    fun formattedPrice(currency: CurrencyMode): String {
        return when (currency) {
            CurrencyMode.DZD -> "${formatDzd(priceDzd)} د.ج"
            CurrencyMode.USD -> String.format(java.util.Locale.US, "$%.2f", priceUsd)
        }
    }
}

data class DigitalProduct(
    val id: String,
    val name: String,
    val subtitleAr: String,
    val badgeAr: String,
    val category: ProductCategory,
    @DrawableRes val imageRes: Int,
    val descriptionAr: String,
    val deliveryNoteAr: String,
    val featuresAr: List<String>,
    val plans: List<PlanOption>
) {
    val startingPlan: PlanOption get() = plans.first()
}

data class HowItWorksStep(
    val number: String,
    val titleAr: String,
    val descriptionAr: String
)

data class TrustPillar(
    val titleAr: String,
    val subtitleAr: String
)

data class FaqItem(
    val id: String,
    val questionAr: String,
    val answerAr: String
)

enum class PaymentMethod(val titleAr: String, val subtitleAr: String) {
    BARIDIMOB("BaridiMob / CCP", "تحويل بريدي فوري بالجزائر"),
    CARD("بطاقة بنكية Visa / Mastercard", "دفع إلكتروني آمن وسريع"),
    USDT("USDT (TRC20 / Binance Pay)", "دفع بالعملات الرقمية بدون عمولة")
}

fun formatDzd(amount: Int): String {
    return java.text.NumberFormat.getNumberInstance(java.util.Locale.US).format(amount)
}

object ProductCatalog {
    val products: List<DigitalProduct> = listOf(
        DigitalProduct(
            id = "canva_pro",
            name = "Canva Pro",
            subtitleAr = "استوديو التصميم الاحترافي بدون حدود",
            badgeAr = "الأكثر مبيعاً",
            category = ProductCategory.DESIGN,
            imageRes = R.drawable.img_canva_pro_1797169172645,
            descriptionAr = "احصل على كامل مزايا Canva Pro على بريدك الإلكتروني الشخصي، مع وصول فوري لملايين القوالب والأدوات الذكية لتصاميم احترافية في ثوانٍ.",
            deliveryNoteAr = "تفعيل عبر دعوة رسمية على بريدك الإلكتروني خلال 5 إلى 15 دقيقة.",
            featuresAr = listOf(
                "تفعيل رسمي مباشر على بريدك الشخصي دون طلب كلمة المرور",
                "أكثر من 100 مليون صورة وفيديو وقالب جاهز للاستخدام التجاري",
                "أداة إزالة الخلفية بضغطة زر وأدوات Magic Studio بالذكاء الاصطناعي",
                "إنشاء وتنظيم الهوية البصرية (Brand Kit) وتصدير بدقة فائقة",
                "ضمان كامل المدة واستبدال فوري في حال حدوث أي انقطاع"
            ),
            plans = listOf(
                PlanOption(
                    id = "canva_1m",
                    titleAr = "خطة شهر واحد",
                    durationLabelAr = "1 شهر",
                    priceDzd = 600,
                    priceUsd = 3.99
                ),
                PlanOption(
                    id = "canva_6m",
                    titleAr = "خطة 6 أشهر",
                    durationLabelAr = "6 أشهر",
                    priceDzd = 1900,
                    priceUsd = 11.99,
                    tagAr = "توفير 45%"
                ),
                PlanOption(
                    id = "canva_12m",
                    titleAr = "خطة سنة كاملة",
                    durationLabelAr = "12 شهر",
                    priceDzd = 2900,
                    priceUsd = 17.99,
                    tagAr = "الأكثر طلباً"
                )
            )
        ),
        DigitalProduct(
            id = "gemini_pro",
            name = "Gemini Pro",
            subtitleAr = "مساعد الذكاء الاصطناعي المتطور + 2TB سحابية",
            badgeAr = "قوة الذكاء الاصطناعي",
            category = ProductCategory.AI,
            imageRes = R.drawable.img_gemini_pro_1797169176602,
            descriptionAr = "ارتقِ بإنتاجيتك مع اشتراك Gemini Pro (Google AI Pro) الذي يمنحك أقوى قدرات التحليل، البرمجة، البحث العميق، ومساحة 2 تيرابايت على Google One.",
            deliveryNoteAr = "تفعيل آمن عبر ترقية حسابك أو تسليم حساب خاص جاهز فور تأكيد الطلب.",
            featuresAr = listOf(
                "وصول أولوية لأحدث نماذج Gemini Pro و Deep Research",
                "مساحة تخزين سحابية 2TB ضمن Google One لحسابك",
                "تكامل مباشر داخل Gmail و Google Docs و Sheets",
                "تحليل المستندات الطويلة، الأكواد البرمجية، والصور بدقة متقدمة",
                "ضمان استقرار كامل طوال فترة الاشتراك مع دعم فني مخصص"
            ),
            plans = listOf(
                PlanOption(
                    id = "gemini_1m",
                    titleAr = "خطة شهر واحد",
                    durationLabelAr = "1 شهر",
                    priceDzd = 1400,
                    priceUsd = 6.99
                ),
                PlanOption(
                    id = "gemini_3m",
                    titleAr = "خطة 3 أشهر",
                    durationLabelAr = "3 أشهر",
                    priceDzd = 3600,
                    priceUsd = 17.99,
                    tagAr = "اختيار المحترفين"
                ),
                PlanOption(
                    id = "gemini_12m",
                    titleAr = "خطة سنة كاملة",
                    durationLabelAr = "12 شهر",
                    priceDzd = 11500,
                    priceUsd = 59.00,
                    tagAr = "أفضل قيمة"
                )
            )
        ),
        DigitalProduct(
            id = "creative_duo",
            name = "Creative Pro Duo",
            subtitleAr = "Canva Pro + Gemini Pro في باقة واحدة",
            badgeAr = "وفر 25%",
            category = ProductCategory.BUNDLE,
            imageRes = R.drawable.img_hero_banner_1797169175449,
            descriptionAr = "الباقة المتكاملة لصناع المحتوى وأصحاب المشاريع: اجمع بين قوة التصميم في Canva Pro وذكاء Gemini Pro بأقل تكلفة شهرية أو سنوية.",
            deliveryNoteAr = "تفعيل مزدوج وسريع على بريدك الإلكتروني مع أولوية قصوى في الدعم.",
            featuresAr = listOf(
                "تشمل اشتراك Canva Pro الكامل + اشتراك Gemini Pro الكامل",
                "توفير فوري بنسبة 25% مقارنة بشراء كل اشتراك على حدة",
                "مثالية لصناعة المحتوى، التسويق الرقمي، وإدارة الأعمال",
                "تفعيل موثوق دون الحاجة لمشاركة بيانات حساسة",
                "دعم فني VIP عبر واتساب وتيليجرام طوال الأسبوع"
            ),
            plans = listOf(
                PlanOption(
                    id = "duo_1m",
                    titleAr = "باقة الثنائي الشهرية",
                    durationLabelAr = "1 شهر",
                    priceDzd = 1750,
                    priceUsd = 8.99
                ),
                PlanOption(
                    id = "duo_6m",
                    titleAr = "باقة الثنائي 6 أشهر",
                    durationLabelAr = "6 أشهر",
                    priceDzd = 6900,
                    priceUsd = 34.99,
                    tagAr = "وفر 25%"
                ),
                PlanOption(
                    id = "duo_12m",
                    titleAr = "الباقة السنوية الشاملة",
                    durationLabelAr = "12 شهر",
                    priceDzd = 12900,
                    priceUsd = 64.99,
                    tagAr = "أقصى توفير"
                )
            )
        )
    )

    val howItWorks: List<HowItWorksStep> = listOf(
        HowItWorksStep(
            number = "01",
            titleAr = "اختر المنتج والمدة",
            descriptionAr = "حدد اشتراك Canva Pro أو Gemini Pro أو الباقة المجمعة واختر المدة المناسبة لميزانيتك."
        ),
        HowItWorksStep(
            number = "02",
            titleAr = "أدخل بريد التفعيل",
            descriptionAr = "زودنا بالبريد الإلكتروني الذي ترغب بالتفعيل عليه واختر وسيلة الدفع المفضلة لديك."
        ),
        HowItWorksStep(
            number = "03",
            titleAr = "تفعيل فوري ومضمون",
            descriptionAr = "يصلك التفعيل خلال دقائق على بريدك الشخصي مع ضمان كامل المدة ودعم مستمر."
        )
    )

    val trustPillars: List<TrustPillar> = listOf(
        TrustPillar("تفعيل فوري", "خلال 5 - 15 دقيقة"),
        TrustPillar("حسابك الشخصي", "بدون مشاركة كلمة السر"),
        TrustPillar("ضمان كامل", "تعويض فوري طوال المدة"),
        TrustPillar("دعم 24/7", "مرافقة مباشرة بعد الشراء")
    )

    val faqs: List<FaqItem> = listOf(
        FaqItem(
            id = "faq_1",
            questionAr = "هل يتم تفعيل Canva Pro على حسابي الشخصي الحالي؟",
            answerAr = "نعم، يتم إرسال دعوة رسمية مباشرة إلى بريدك الإلكتروني المسجل في Canva لتفعيل المزايا الاحترافية مع بقاء تصاميمك السابقة خاصة بك تماماً."
        ),
        FaqItem(
            id = "faq_2",
            questionAr = "كيف يعمل اشتراك Gemini Pro وهل يشمل مساحة التخزين؟",
            answerAr = "نعم، تمنحك باقة Gemini Pro صلاحية الوصول لأحدث نماذج الذكاء الاصطناعي من Google بالإضافة إلى 2 تيرابايت تخزين سحابي على Google One وتكامل Docs و Gmail."
        ),
        FaqItem(
            id = "faq_3",
            questionAr = "كم يستغرق وصول التفعيل بعد إتمام الطلب؟",
            answerAr = "تُعالج الطلبات بشكل شبه فوري وتستغرق عادةً من 5 إلى 15 دقيقة خلال ساعات العمل، مع إمكانية متابعة حالة الطلب مباشرة من تبويب طلباتي."
        ),
        FaqItem(
            id = "faq_4",
            questionAr = "ما هي وسائل الدفع المتاحة في متجر Ab_sub؟",
            answerAr = "نوفر الدفع عبر BaridiMob و CCP للعملاء داخل الجزائر، بالإضافة إلى البطاقات البنكية (Visa/Mastercard) و USDT بدون عمولات إضافية."
        )
    )

    const val INSTAGRAM_URL = "https://www.instagram.com/ab_sub?dmpr=MW85OXhvb3RtNGMzZA=="
    const val INSTAGRAM_HANDLE = "@ab_sub"
    const val FACEBOOK_URL = "https://www.facebook.com/profile.php?id=61596466709445"
    const val LANDING_PAGE_URL = "https://absub-creative-pro-hub.lovable.app/"

    fun findProduct(productId: String): DigitalProduct? = products.find { it.id == productId }
}
