from django.core.management.base import BaseCommand

from projects.constants import STATUS_OPEN
from projects.models import Project, Skill
from users.models import User

DEMO_USERS = (
    ("maria@yandex.ru", "password", "Мария", "Иванова", "+79001112233", "Python-разработчик."),
    ("alex@example.com", "password", "Алексей", "Петров", "+79002223344", "Fullstack."),
    ("elena@example.com", "password", "Елена", "Смирнова", "+79003334455", "Дизайнер."),
)

TAGS = ("Python", "Django", "React", "PostgreSQL", "Docker")


class Command(BaseCommand):
    help = "заливает тестовых юзеров и проекты"

    def handle(self, *args, **options):
        accs = []
        for mail, pwd, nm, sn, ph, bio in DEMO_USERS:
            u, new = User.objects.get_or_create(
                email=mail,
                defaults={"name": nm, "surname": sn, "phone": ph, "about": bio},
            )
            if new:
                u.set_password(pwd)
                u.save()
                self.stdout.write(f"+ юзер {mail}")
            accs.append(u)

        tag_map = {}
        for t in TAGS:
            obj, _ = Skill.objects.get_or_create(name=t)
            tag_map[t] = obj

        samples = (
            ("TeamFinder 2.0", "Платформа для поиска команды.", accs[0], ("Python", "Django")),
            ("Трекер привычек", "Мобилка для привычек.", accs[1], ("React", "PostgreSQL")),
            ("UI-kit", "Дизайн-система.", accs[2], ("React",)),
        )
        for title, text, author, need in samples:
            pr, new = Project.objects.get_or_create(
                name=title,
                owner=author,
                defaults={"description": text, "status": STATUS_OPEN},
            )
            if new:
                pr.participants.add(author)
                for t in need:
                    pr.skills.add(tag_map[t])
                self.stdout.write(f"+ проект {title}")

        adm, new = User.objects.get_or_create(
            email="admin@teamfinder.ru",
            defaults={
                "name": "Админ",
                "surname": "Системы",
                "phone": "+79009998877",
                "is_staff": True,
                "is_superuser": True,
            },
        )
        if new:
            adm.set_password("admin")
            adm.save()

        self.stdout.write(self.style.SUCCESS("готово"))
