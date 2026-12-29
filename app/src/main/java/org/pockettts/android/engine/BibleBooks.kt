package org.pockettts.android.engine

/** Display name followed by accepted spellings. Numbered books keep their digit in the key. */
internal object BibleBooks {
    fun names(language: String): Map<String, String> {
        val rows = when (language) {
            "de" -> """
Genesis|Genesis,Gen,1Mose,1Mos
Exodus|Exodus,Ex,2Mose,2Mos
Levitikus|Levitikus,Lev,3Mose,3Mos
Numeri|Numeri,Num,4Mose,4Mos
Deuteronomium|Deuteronomium,Dtn,Deut,5Mose,5Mos
Josua|Josua,Jos
Richter|Richter,Ri
Rut|Rut,Ruth
Erstes Buch Samuel|1Samuel,1Sam
Zweites Buch Samuel|2Samuel,2Sam
Erstes Buch der Könige|1Könige,1Kön,1Koen
Zweites Buch der Könige|2Könige,2Kön,2Koen
Erstes Buch der Chronik|1Chronik,1Chr,1Chron
Zweites Buch der Chronik|2Chronik,2Chr,2Chron
Esra|Esra,Esr
Nehemia|Nehemia,Neh
Ester|Ester,Est,Esth,Esther
Hiob|Hiob,Ijob,Hi,Ij
Psalm|Psalm,Ps,Psalmen
Sprüche|Sprüche,Spr,Sprichwörter
Prediger|Prediger,Pred,Koh,Kohelet
Hohelied|Hohelied,Hld
Jesaja|Jesaja,Jes
Jeremia|Jeremia,Jer
Klagelieder|Klagelieder,Klgl
Ezechiel|Ezechiel,Hesekiel,Hes,Ez
Daniel|Daniel,Dan
Hosea|Hosea,Hos
Joel|Joel,Joël
Amos|Amos
Obadja|Obadja,Obd
Jona|Jona
Micha|Micha,Mi
Nahum|Nahum,Nah
Habakuk|Habakuk,Hab
Zefanja|Zefanja,Zef,Zep
Haggai|Haggai,Hag
Sacharja|Sacharja,Sach
Maleachi|Maleachi,Mal
Matthäus|Matthäus,Mt,Matt,Matth
Markus|Markus,Mk,Mrk
Lukas|Lukas,Lk,Luk
Johannes|Johannes,Joh,Jn
Apostelgeschichte|Apostelgeschichte,Apg
Römer|Römer,Röm,Roem
Erster Korintherbrief|1Korinther,1Kor,1Korintherbrief
Zweiter Korintherbrief|2Korinther,2Kor,2Korintherbrief
Galater|Galater,Gal
Epheser|Epheser,Eph
Philipper|Philipper,Phil
Kolosser|Kolosser,Kol
Erster Thessalonicherbrief|1Thessalonicher,1Thess,1Thes,1Thessalonicherbrief
Zweiter Thessalonicherbrief|2Thessalonicher,2Thess,2Thes,2Thessalonicherbrief
Erster Timotheusbrief|1Timotheus,1Tim,1Timotheusbrief
Zweiter Timotheusbrief|2Timotheus,2Tim,2Timotheusbrief
Titus|Titus,Tit
Philemon|Philemon,Phlm
Hebräer|Hebräer,Hebr,Heb
Jakobus|Jakobus,Jak
Erster Petrusbrief|1Petrus,1Petr,1Pet,1Petrusbrief
Zweiter Petrusbrief|2Petrus,2Petr,2Pet,2Petrusbrief
Erster Johannesbrief|1Johannes,1Joh,1Jn,1Johannesbrief
Zweiter Johannesbrief|2Johannes,2Joh,2Jn,2Johannesbrief
Dritter Johannesbrief|3Johannes,3Joh,3Jn,3Johannesbrief
Judas|Judas,Jud
Offenbarung|Offenbarung,Offb,Apk
Tobit|Tobit,Tob,Tobias
Judit|Judit,Jdt,Judith
Weisheit|Weisheit,Weish
Sirach|Sirach,Sir
Baruch|Baruch,Bar
Erstes Buch der Makkabäer|1Makkabäer,1Makk
Zweites Buch der Makkabäer|2Makkabäer,2Makk
"""
            "en" -> """
Genesis|Genesis,Gen,Ge,Gn
Exodus|Exodus,Ex,Exod
Leviticus|Leviticus,Lev,Lv
Numbers|Numbers,Num,Nm
Deuteronomy|Deuteronomy,Deut,Dt
Joshua|Joshua,Josh,Jos
Judges|Judges,Judg,Jdg
Ruth|Ruth,Ru
First Samuel|1Samuel,1Sam,1Sa
Second Samuel|2Samuel,2Sam,2Sa
First Kings|1Kings,1Kgs,1Ki
Second Kings|2Kings,2Kgs,2Ki
First Chronicles|1Chronicles,1Chr,1Chron,1Ch
Second Chronicles|2Chronicles,2Chr,2Chron,2Ch
Ezra|Ezra,Ezr
Nehemiah|Nehemiah,Neh
Esther|Esther,Est,Esth
Job|Job,Jb
Psalm|Psalm,Ps,Psa,Psalms,Pss
Proverbs|Proverbs,Prov,Pr
Ecclesiastes|Ecclesiastes,Eccl,Ecc
Song of Solomon|Song of Solomon,Song,Cant
Isaiah|Isaiah,Isa
Jeremiah|Jeremiah,Jer
Lamentations|Lamentations,Lam
Ezekiel|Ezekiel,Ezek,Eze
Daniel|Daniel,Dan,Dn
Hosea|Hosea,Hos
Joel|Joel,Jl
Amos|Amos
Obadiah|Obadiah,Obad
Jonah|Jonah,Jon
Micah|Micah,Mic
Nahum|Nahum,Nah
Habakkuk|Habakkuk,Hab
Zephaniah|Zephaniah,Zeph
Haggai|Haggai,Hag
Zechariah|Zechariah,Zech
Malachi|Malachi,Mal
Matthew|Matthew,Matt,Mt,Mat
Mark|Mark,Mk,Mrk
Luke|Luke,Lk,Luk
John|John,Jn,Joh,Jhn
Acts|Acts,Ac
Romans|Romans,Rom,Ro
First Corinthians|1Corinthians,1Cor,1Co
Second Corinthians|2Corinthians,2Cor,2Co
Galatians|Galatians,Gal
Ephesians|Ephesians,Eph
Philippians|Philippians,Phil,Php
Colossians|Colossians,Col
First Thessalonians|1Thessalonians,1Thess,1Thes,1Th
Second Thessalonians|2Thessalonians,2Thess,2Thes,2Th
First Timothy|1Timothy,1Tim,1Ti
Second Timothy|2Timothy,2Tim,2Ti
Titus|Titus,Tit
Philemon|Philemon,Phlm,Phm
Hebrews|Hebrews,Heb
James|James,Jas,Jam
First Peter|1Peter,1Pet,1Pe,1Pt
Second Peter|2Peter,2Pet,2Pe,2Pt
First John|1John,1Jn,1Jhn
Second John|2John,2Jn,2Jhn
Third John|3John,3Jn,3Jhn
Jude|Jude
Revelation|Revelation,Rev,Re
Tobit|Tobit,Tob
Judith|Judith,Jdt
Wisdom|Wisdom,Wis
Sirach|Sirach,Sir
Baruch|Baruch,Bar
First Maccabees|1Maccabees,1Macc,1Mac
Second Maccabees|2Maccabees,2Macc,2Mac
"""
            "es" -> """
Génesis|Génesis,Gn,Gen
Éxodo|Éxodo,Ex,Éx
Levítico|Levítico,Lev,Lv
Números|Números,Nm,Num
Deuteronomio|Deuteronomio,Dt,Deut
Josué|Josué,Jos
Jueces|Jueces,Jue,Jc
Rut|Rut,Rt
Primero Samuel|1Samuel,1Sam,1S
Segundo Samuel|2Samuel,2Sam,2S
Primero Reyes|1Reyes,1Re,1R
Segundo Reyes|2Reyes,2Re,2R
Primera Crónicas|1Crónicas,1Cr,1Cron
Segunda Crónicas|2Crónicas,2Cr,2Cron
Esdras|Esdras,Esd
Nehemías|Nehemías,Neh
Ester|Ester,Est
Job|Job,Jb
Salmo|Salmo,Sal,Salmos
Proverbios|Proverbios,Pr,Prov
Eclesiastés|Eclesiastés,Ecl
Cantar de los Cantares|Cantar de los Cantares,Cant,Ct
Isaías|Isaías,Is
Jeremías|Jeremías,Jer,Jr
Lamentaciones|Lamentaciones,Lam,Lm
Ezequiel|Ezequiel,Ez
Daniel|Daniel,Dan,Dn
Oseas|Oseas,Os
Joel|Joel,Jl
Amós|Amós,Am
Abdías|Abdías,Abd
Jonás|Jonás,Jon
Miqueas|Miqueas,Miq
Nahúm|Nahúm,Nah
Habacuc|Habacuc,Hab
Sofonías|Sofonías,Sof
Hageo|Hageo,Ag
Zacarías|Zacarías,Zac
Malaquías|Malaquías,Mal
Mateo|Mateo,Mt,Mat
Marcos|Marcos,Mc,Mr
Lucas|Lucas,Lc
Juan|Juan,Jn
Hechos|Hechos,Hch
Romanos|Romanos,Rom,Rm
Primera Corintios|1Corintios,1Cor,1Co
Segunda Corintios|2Corintios,2Cor,2Co
Gálatas|Gálatas,Gal,Gál
Efesios|Efesios,Ef
Filipenses|Filipenses,Flp,Fil
Colosenses|Colosenses,Col
Primera Tesalonicenses|1Tesalonicenses,1Tes,1Ts
Segunda Tesalonicenses|2Tesalonicenses,2Tes,2Ts
Primera Timoteo|1Timoteo,1Tim,1Ti
Segunda Timoteo|2Timoteo,2Tim,2Ti
Tito|Tito,Tit
Filemón|Filemón,Flm
Hebreos|Hebreos,Heb,Hb
Santiago|Santiago,Sant,Stg
Primera Pedro|1Pedro,1Pe,1P
Segunda Pedro|2Pedro,2Pe,2P
Primera Juan|1Juan,1Jn
Segunda Juan|2Juan,2Jn
Tercera Juan|3Juan,3Jn
Judas|Judas,Jud
Apocalipsis|Apocalipsis,Ap,Apoc
Tobías|Tobías,Tob
Judit|Judit,Jdt
Sabiduría|Sabiduría,Sab
Eclesiástico|Eclesiástico,Eclo,Sir
Baruc|Baruc,Bar
Primero Macabeos|1Macabeos,1Mac
Segundo Macabeos|2Macabeos,2Mac
"""
            "it" -> """
Genesi|Genesi,Gen,Gn
Esodo|Esodo,Es
Levitico|Levitico,Lv,Lev
Numeri|Numeri,Nm,Num
Deuteronomio|Deuteronomio,Dt,Deut
Giosuè|Giosuè,Gs
Giudici|Giudici,Gdc
Rut|Rut,Rt
Primo Samuele|1Samuele,1Sam
Secondo Samuele|2Samuele,2Sam
Primo Re|1Re
Secondo Re|2Re
Prima Cronache|1Cronache,1Cr
Seconda Cronache|2Cronache,2Cr
Esdra|Esdra,Esd
Neemia|Neemia,Ne
Ester|Ester,Est
Giobbe|Giobbe,Gb
Salmo|Salmo,Sal,Salmi
Proverbi|Proverbi,Pr,Pro
Qoèlet|Qoèlet,Qo
Cantico dei cantici|Cantico dei cantici,Ct
Isaia|Isaia,Is
Geremia|Geremia,Ger
Lamentazioni|Lamentazioni,Lam
Ezechiele|Ezechiele,Ez
Daniele|Daniele,Dn
Osea|Osea,Os
Gioele|Gioele,Gl
Amos|Amos,Am
Abdia|Abdia,Abd
Giona|Giona,Gio
Michea|Michea,Mi
Naum|Naum,Na
Abacuc|Abacuc,Ab
Sofonia|Sofonia,Sof
Aggeo|Aggeo,Ag
Zaccaria|Zaccaria,Zc
Malachia|Malachia,Ml
Matteo|Matteo,Mt
Marco|Marco,Mc
Luca|Luca,Lc
Giovanni|Giovanni,Gv
Atti|Atti,At
Romani|Romani,Rm
Prima Corinzi|1Corinzi,1Cor
Seconda Corinzi|2Corinzi,2Cor
Galati|Galati,Gal
Efesini|Efesini,Ef
Filippesi|Filippesi,Fil
Colossesi|Colossesi,Col
Prima Tessalonicesi|1Tessalonicesi,1Ts
Seconda Tessalonicesi|2Tessalonicesi,2Ts
Prima Timoteo|1Timoteo,1Tm
Seconda Timoteo|2Timoteo,2Tm
Tito|Tito,Tt
Filemone|Filemone,Fm
Ebrei|Ebrei,Eb
Giacomo|Giacomo,Gc
Prima Pietro|1Pietro,1Pt
Seconda Pietro|2Pietro,2Pt
Prima Giovanni|1Giovanni,1Gv
Seconda Giovanni|2Giovanni,2Gv
Terza Giovanni|3Giovanni,3Gv
Giuda|Giuda,Gd
Apocalisse|Apocalisse,Ap
Tobia|Tobia,Tb
Giuditta|Giuditta,Gdt
Sapienza|Sapienza,Sap
Siracide|Siracide,Sir
Baruc|Baruc,Bar
Primo Maccabei|1Maccabei,1Mac
Secondo Maccabei|2Maccabei,2Mac
"""
            "pt" -> """
Gênesis|Gênesis,Gn,Gen
Êxodo|Êxodo,Ex,Êx
Levítico|Levítico,Lv,Lev
Números|Números,Nm,Num
Deuteronômio|Deuteronômio,Dt,Deut
Josué|Josué,Js
Juízes|Juízes,Jz
Rute|Rute,Rt
Primeiro Samuel|1Samuel,1Sm,1Sam
Segundo Samuel|2Samuel,2Sm,2Sam
Primeiro Reis|1Reis,1Rs
Segundo Reis|2Reis,2Rs
Primeira Crônicas|1Crônicas,1Cr
Segunda Crônicas|2Crônicas,2Cr
Esdras|Esdras,Ed
Neemias|Neemias,Ne
Ester|Ester,Et
Jó|Jó
Salmo|Salmo,Sl,Salmos
Provérbios|Provérbios,Pv
Eclesiastes|Eclesiastes,Ec
Cântico dos Cânticos|Cântico dos Cânticos,Ct
Isaías|Isaías,Is
Jeremias|Jeremias,Jr
Lamentações|Lamentações,Lm
Ezequiel|Ezequiel,Ez
Daniel|Daniel,Dn
Oseias|Oseias,Os
Joel|Joel,Jl
Amós|Amós,Am
Obadias|Obadias,Ob
Jonas|Jonas,Jn
Miqueias|Miqueias,Mq
Naum|Naum,Na
Habacuque|Habacuque,Hc
Sofonias|Sofonias,Sf
Ageu|Ageu,Ag
Zacarias|Zacarias,Zc
Malaquias|Malaquias,Ml
Mateus|Mateus,Mt
Marcos|Marcos,Mc
Lucas|Lucas,Lc
João|João,Jo
Atos|Atos,At
Romanos|Romanos,Rm
Primeira Coríntios|1Coríntios,1Co,1Cor
Segunda Coríntios|2Coríntios,2Co,2Cor
Gálatas|Gálatas,Gl
Efésios|Efésios,Ef
Filipenses|Filipenses,Fp
Colossenses|Colossenses,Cl
Primeira Tessalonicenses|1Tessalonicenses,1Ts
Segunda Tessalonicenses|2Tessalonicenses,2Ts
Primeira Timóteo|1Timóteo,1Tm
Segunda Timóteo|2Timóteo,2Tm
Tito|Tito,Tt
Filemom|Filemom,Fm
Hebreus|Hebreus,Hb
Tiago|Tiago,Tg
Primeira Pedro|1Pedro,1Pe
Segunda Pedro|2Pedro,2Pe
Primeira João|1João,1Jo
Segunda João|2João,2Jo
Terceira João|3João,3Jo
Judas|Judas,Jd
Apocalipse|Apocalipse,Ap
Tobias|Tobias,Tb
Judite|Judite,Jt
Sabedoria|Sabedoria,Sb
Eclesiástico|Eclesiástico,Eclo
Baruc|Baruc,Br
Primeiro Macabeus|1Macabeus,1Mcb
Segundo Macabeus|2Macabeus,2Mcb
"""
            "pl" -> """
Księga Rodzaju|Rdz,Rodzaju,1Mż
Księga Wyjścia|Wj,Wyjścia,2Mż
Księga Kapłańska|Kpł,Kapłańska,3Mż
Księga Liczb|Lb,Liczb,4Mż
Księga Powtórzonego Prawa|Pwt,Powtórzonego Prawa,5Mż
Księga Jozuego|Joz,Jozuego
Księga Sędziów|Sdz,Sędziów
Księga Rut|Rt,Rut
Pierwsza Księga Samuela|1Sm,1Sam
Druga Księga Samuela|2Sm,2Sam
Pierwsza Księga Królewska|1Krl
Druga Księga Królewska|2Krl
Pierwsza Księga Kronik|1Krn
Druga Księga Kronik|2Krn
Księga Ezdrasza|Ezd,Ezdrasza
Księga Nehemiasza|Ne,Neh,Nehemiasza
Księga Estery|Est,Estery
Księga Hioba|Hi,Jb,Job,Hioba
Psalm|Ps,Psalm
Księga Przysłów|Prz,Przysłów
Księga Koheleta|Koh,Kzn,Ekl,Koheleta
Pieśń nad Pieśniami|Pnp,Pieśń nad Pieśniami
Księga Izajasza|Iz,Izajasza
Księga Jeremiasza|Jr,Jeremiasza
Lamentacje|Lm,Tr,Lamentacje
Księga Ezechiela|Ez,Ezechiela
Księga Daniela|Dn,Daniela
Księga Ozeasza|Oz,Ozeasza
Księga Joela|Jl,Joela
Księga Amosa|Am,Amosa
Księga Abdiasza|Ab,Abd,Abdiasza
Księga Jonasza|Jon,Jo,Jonasza
Księga Micheasza|Mi,Micheasza
Księga Nahuma|Na,Nahuma,Księga Nahuma
Księga Habakuka|Ha,Hab,Habakuka
Księga Sofoniasza|So,Sofoniasza
Księga Aggeusza|Ag,Aggeusza
Księga Zachariasza|Za,Zachariasza
Księga Malachiasza|Ml,Malachiasza
Księga Tobiasza|Tb,Tob,Tobiasza
Księga Judyty|Jdt,Judyty
Księga Mądrości|Mdr,Mądrości
Mądrość Syracha|Syr,Syracha
Księga Barucha|Ba,Bar,Barucha
Pierwsza Księga Machabejska|1Mch,1Mach
Druga Księga Machabejska|2Mch,2Mach
Ewangelia Mateusza|Mt,Mateusza,Ewangelia Mateusza
Ewangelia Marka|Mk,Marka,Ewangelia Marka
Ewangelia Łukasza|Łk,Lk,Łukasza,Ewangelia Łukasza
Ewangelia Jana|J,Jn,Jana,Ewangelia Jana
Dzieje Apostolskie|Dz,Dzieje Apostolskie
List do Rzymian|Rz,List do Rzymian
Pierwszy List do Koryntian|1Kor
Drugi List do Koryntian|2Kor
List do Galatów|Ga,List do Galatów
List do Efezjan|Ef,List do Efezjan
List do Filipian|Flp,Fil,List do Filipian
List do Kolosan|Kol,List do Kolosan
Pierwszy List do Tesaloniczan|1Tes,1Ts
Drugi List do Tesaloniczan|2Tes,2Ts
Pierwszy List do Tymoteusza|1Tm,1Tym
Drugi List do Tymoteusza|2Tm,2Tym
List do Tytusa|Tt,Tyt,List do Tytusa
List do Filemona|Flm,Filem,List do Filemona
List do Hebrajczyków|Hbr,Heb,List do Hebrajczyków
List Jakuba|Jk,List Jakuba
Pierwszy List Piotra|1P,1Pt
Drugi List Piotra|2P,2Pt
Pierwszy List Jana|1J,1Jn
Drugi List Jana|2J,2Jn
Trzeci List Jana|3J,3Jn
List Judy|Jud,List Judy
Apokalipsa Jana|Ap,Obj,Apokalipsa,Apokalipsa Jana
"""
            else -> return emptyMap()
        }
        return buildMap {
            for (row in rows.trim().lines()) {
                val name = row.substringBefore('|')
                for (key in row.substringAfter('|').split(',')) put(key.lowercase(), name)
            }
        }
    }
}
