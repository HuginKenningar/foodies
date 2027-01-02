package foodies.designsystem.icon

import androidx.annotation.DrawableRes
import foodies.designsystem.R

enum class FoodiesIcon(@param:DrawableRes val drawable: Int) {
    TODAY(R.drawable.ic_today),
    MENUS(R.drawable.ic_restaurant_menu),
    HOME(R.drawable.ic_home),
    PROGRESS(R.drawable.ic_monitoring),
    PROFILE(R.drawable.ic_person),
    ADD(R.drawable.ic_add),
    REMOVE(R.drawable.ic_remove),
    CLOSE(R.drawable.ic_close),
    SEARCH(R.drawable.ic_search),
    PREVIOUS(R.drawable.ic_chevron_left),
    NEXT(R.drawable.ic_chevron_right),
    DELETE(R.drawable.ic_delete),
    EDIT(R.drawable.ic_edit),
    BACK(R.drawable.ic_arrow_back),
    COPY(R.drawable.ic_content_copy),
    CHECK(R.drawable.ic_check),
}
