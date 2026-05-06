package layout


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ratings_table")
data class favoritePlaceRating(
    @PrimaryKey(autoGenerate = false)
    var name : String = "",
    var rating : Int =0,
    var coment : String = ""
)
