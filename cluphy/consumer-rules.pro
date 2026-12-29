# The SDK uses no reflection; only its public API must survive shrinking in host apps.
-keep public class com.wzagroup.cluphy.Cluphy { public *; }
-keep public class com.wzagroup.cluphy.CluphyConfig { public *; }
-keep public class com.wzagroup.cluphy.CluphyConfig$Builder { public *; }
