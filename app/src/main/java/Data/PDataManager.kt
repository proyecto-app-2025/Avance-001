package Data

import Entity.Profile

// Manejo de perfiles en memoria (lista local). No es persistente: se pierde al cerrar la app.
object PDataManager : ProfileDataManager {

    private var profileList = mutableListOf<Profile>()

    // Agrega un perfil a la lista.
    override fun add(profile: Profile) {
        profileList.add(profile)
    }

    // Elimina un perfil por ID.
    override fun remove(id: String) {
        profileList.removeIf { it.ID.trim() == id.trim() }
    }

    // Actualiza un perfil: elimina el registro anterior por ID y agrega el nuevo.
    override fun update(profile: Profile) {
        remove(profile.ID)
        add(profile)
    }

    // Retorna todos los perfiles cargados.
    override fun getAll() = profileList

    // Busca un perfil por ID.
    override fun getById(id: String): Profile? {
        val result = profileList.filter { it.ID.trim() == id.trim() }
        return if (result.any()) result[0] else null
    }

    // Busca un perfil por nombre completo (FullName()).
    override fun getByFullName(fullname: String): Profile? {
        val result = profileList.filter { it.FullName() == fullname.trim() }
        return if (result.any()) result[0] else null
    }
}
