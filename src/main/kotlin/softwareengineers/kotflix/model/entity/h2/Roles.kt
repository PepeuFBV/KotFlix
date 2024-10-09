package softwareengineers.kotflix.model.entity.h2

class Roles {

    enum class Role {
        ADMIN,
        USER
    }

    companion object {
        fun getRole(role: String): Role {
            return when (role) {
                "ADMIN" -> Role.ADMIN
                "USER" -> Role.USER
                else -> throw IllegalArgumentException("Invalid role")
            }
        }
    }

}