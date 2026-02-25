package com.hb.watchlist.data

/**
 * Données mock pour tester l'UI détail film sans l'API TMDB.
 * Un seul film exemple pour le développement.
 */
object FilmMock {

    private const val REMOTE_ID = 603
    private const val TITRE = "Matrix"
    private const val POSTER_PLACEHOLDER = "" // vide = utiliser placeholder Compose
    private const val SYNOPSIS = "Thomas Anderson mène une vie ordinaire. La nuit, il est Neo, un pirate informatique réputé. Un jour, il est contacté par Morpheus qui lui révèle que le monde n'est qu'un vaste simulacre et que lui seul peut libérer l'humanité."
    private val GENRES = listOf("Science-fiction", "Action", "Thriller")
    private const val DATE_SORTIE = "1999-03-31"
    private const val DUREE_MIN = 136

    /** Retourne un FilmDetail mock pour le remoteId donné, ou null si inconnu. */
    fun getByRemoteId(remoteId: Int): FilmDetail? {
        if (remoteId != REMOTE_ID) return null
        return FilmDetail(
            remoteId = REMOTE_ID,
            titre = TITRE,
            posterUrl = POSTER_PLACEHOLDER,
            synopsis = SYNOPSIS,
            genres = GENRES,
            dateSortie = DATE_SORTIE,
            duree = DUREE_MIN,
            statut = "A_VOIR",
            nbListes = 0
        )
    }

    /** Pour le carousel / home : liste de films avec remoteId pour la navigation. */
    fun carouselFilms(): List<FilmDetail> = listOf(
        getByRemoteId(REMOTE_ID)!!.copy(titre = "Matrix"),
        FilmDetail(remoteId = 155, titre = "The Dark Knight", posterUrl = "", synopsis = "", genres = listOf("Action", "Drame"), dateSortie = "2008-07-16", duree = 152, statut = "A_VOIR", nbListes = 0),
        FilmDetail(remoteId = 27205, titre = "Inception", posterUrl = "", synopsis = "", genres = listOf("Science-fiction", "Thriller"), dateSortie = "2010-07-15", duree = 148, statut = "A_VOIR", nbListes = 0)
    )
}
