package app.qurancorewords.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.qurancorewords.AppContainer

@Composable
fun AboutScreen(container: AppContainer) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
    ) {
        Text(
            text = "Quran Core Words",
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = "Источник списка: документ «500 слов, покрывающих 80% Корана.pdf».",
            modifier = Modifier.padding(top = 16.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = "Источник, указанный автором документа: https://t.me/jalal_abadi",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = "«Около 80%» относится к покрытию словоупотреблений по утверждению автора, " +
                "а не к гарантии понимания 80% Корана. Для понимания текста необходима грамматика " +
                "арабского языка, как минимум спряжение глаголов.",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = "Большинство аудио — записи word-by-word Quran.com. Для части слов используется автоматический синтез речи. Аудио не заменяет проверку произношения преподавателем.",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = "Текст аятов: Tanzil Quran Text, Creative Commons Attribution 3.0, https://tanzil.net/.",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = "Список 99 имён: Aladhan API, https://api.aladhan.com/v1/asmaAlHusna. Русские пояснения подготовлены для Quran Core Words.",
            modifier = Modifier.padding(top = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
        Text(
            text = "Шрифт: Noto Naskh Arabic, SIL Open Font License 1.1.",
            modifier = Modifier.padding(top = 16.dp),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
