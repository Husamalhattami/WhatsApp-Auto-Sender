package com.example.data

import com.example.model.MessageTemplate

object TemplateRepository {
    fun getDefaultTemplates(): List<MessageTemplate> {
        return listOf(
            MessageTemplate(
                id = "tpl_1",
                title = "تحية وترحيب عام",
                content = "مرحباً {name}، أتمنى أن تكون بخير وبصحة جيدة. نود أن نشاركك أحدث التحديثات والعروض لدينا.",
                category = "عام"
            ),
            MessageTemplate(
                id = "tpl_2",
                title = "تذكير بموعد / اجتماع",
                content = "أهلاً {name}، نود تذكيرك بموعدنا القادم غداً. يرجى تأكيد الحضور في حال كان الموعد مناسباً لك.",
                category = "أعمال"
            ),
            MessageTemplate(
                id = "tpl_3",
                title = "عرض خاص وخصم حصري",
                content = "عزيزي {name}، يسرنا تقديم خصم خاص وحصري بنسبة 25% على جميع خدماتنا ومنتجاتنا لفترة محدودة!",
                category = "تسويق"
            ),
            MessageTemplate(
                id = "tpl_4",
                title = "تهنئة ومباركة",
                content = "أجمل التهاني والتبريكات لك يا {name}، نسأل الله لك دوام التوفيق والنجاح والسعادة.",
                category = "مناسبات"
            ),
            MessageTemplate(
                id = "tpl_5",
                title = "متابعة واستفسار خدمة العملاء",
                content = "مرحباً {name}، نود الاطمئنان على رضاك عن خدمتنا الأخيرة. رأيك يهمنا جداً لتحسين جودة العمل.",
                category = "خدمة عملاء"
            )
        )
    }
}
