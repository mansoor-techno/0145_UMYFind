# kotlinx.serialization: keep the generated serializers of our JSON classes.
-keepclassmembers @kotlinx.serialization.Serializable class id.ac.umy.umyfind.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}
