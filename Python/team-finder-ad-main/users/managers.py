from django.contrib.auth.models import BaseUserManager

from users.helpers import make_default_avatar, random_phone


class UserManager(BaseUserManager):
    def create_user(self, email, password=None, **extra):
        if not email:
            raise ValueError("нужен email")
        email = self.normalize_email(email)
        user = self.model(email=email, **extra)
        if not user.phone:
            user.phone = random_phone()
        if not user.avatar:
            user.avatar.save(
                f"av_{user.name}.png",
                make_default_avatar(user.name),
                save=False,
            )
        user.set_password(password)
        user.save(using=self._db)
        return user

    def create_superuser(self, email, password=None, **extra):
        extra.setdefault("is_staff", True)
        extra.setdefault("is_superuser", True)
        extra.setdefault("is_active", True)
        extra.setdefault("name", "Админ")
        extra.setdefault("surname", "Админов")
        return self.create_user(email, password, **extra)
