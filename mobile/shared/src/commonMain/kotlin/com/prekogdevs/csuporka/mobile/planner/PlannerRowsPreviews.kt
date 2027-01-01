package com.prekogdevs.csuporka.mobile.planner

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate

private fun previewDay(day: Int, name: String?, category: Category? = null) = PlannerDay(
    date = LocalDate(2026, 12, day),
    recipe = name?.let { RecipeSummary(RecipeId(Uuid.NIL), it, setOfNotNull(category)) },
)

@Composable
private fun PlannerRowsSamples() {
    Column(Modifier.width(393.dp)) {
        WeekBreak(LocalDate(2026, 11, 16), WeekName.OLDER)
        DayRow(previewDay(3, "Tejfölös hal", Category.FISH).copy(isPast = true), isToday = false, onRecipeClick = {})
        DayRow(previewDay(4, null).copy(isPast = true), isToday = false, onRecipeClick = {})
        DayRow(previewDay(5, "Lencsefőzelék fasírttal", Category.VEGETABLE_STEW), isToday = true, onRecipeClick = {})
        DayRow(previewDay(5, "Rakott krumpli kolbásszal és tejföllel, ahogy nagymama csinálta", Category.POTATO), isToday = true, onRecipeClick = {})
        DayRow(previewDay(5, null), isToday = true, onRecipeClick = {})
        DayRow(previewDay(6, "Rántott hal krumplipürével", Category.FISH), isToday = false, onRecipeClick = {})
        WeekBreak(LocalDate(2026, 12, 7), WeekName.NEXT)
        DayRow(previewDay(7, "Rántott hal krumplipürével", Category.FISH), isToday = false, onRecipeClick = {})
        DayRow(previewDay(9, null), isToday = false, onRecipeClick = {})
        DayRow(previewDay(11, "Rakott krumpli kolbásszal és tejföllel, ahogy nagymama csinálta"), isToday = false, onRecipeClick = {})
    }
}

@Preview(name = "Planner rows, light")
@Composable
private fun PlannerRowsLightPreview() {
    CsuporkaPreview(darkTheme = false) { PlannerRowsSamples() }
}

@Preview(name = "Planner rows, dark")
@Composable
private fun PlannerRowsDarkPreview() {
    CsuporkaPreview(darkTheme = true) { PlannerRowsSamples() }
}
