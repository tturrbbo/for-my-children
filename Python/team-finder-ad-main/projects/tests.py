from django.test import Client, TestCase
from django.urls import reverse

from projects.constants import STATUS_CLOSED, STATUS_OPEN
from projects.models import Project, Skill
from users.models import User


class ProjectsAppTest(TestCase):
    def setUp(self):
        self.client = Client()
        self.owner = User.objects.create_user(
            email="owner@example.com",
            password="password123",
            name="Владелец",
            surname="Проекта",
            phone="+79001110001",
        )
        self.member = User.objects.create_user(
            email="member@example.com",
            password="password123",
            name="Участник",
            surname="Команды",
            phone="+79001110002",
        )
        self.project = Project.objects.create(
            name="Открытый проект",
            description="Тест",
            owner=self.owner,
            status=STATUS_OPEN,
        )
        self.project.participants.add(self.owner)

    def test_project_detail_page(self):
        response = self.client.get(
            reverse("projects:project_detail", args=[self.project.id])
        )
        self.assertEqual(response.status_code, 200)
        self.assertContains(response, "Открытый проект")

    def test_toggle_participate_add_and_remove(self):
        self.client.login(email="member@example.com", password="password123")
        url = reverse("projects:project_toggle_participate", args=[self.project.id])

        response = self.client.post(url)
        self.assertEqual(response.status_code, 200)
        self.assertTrue(response.json()["participant"])
        self.assertIn(self.member, self.project.participants.all())

        response = self.client.post(url)
        self.assertEqual(response.status_code, 200)
        self.assertFalse(response.json()["participant"])
        self.assertNotIn(self.member, self.project.participants.all())

    def test_complete_project(self):
        self.client.login(email="owner@example.com", password="password123")
        response = self.client.post(
            reverse("projects:project_complete", args=[self.project.id])
        )
        self.assertEqual(response.status_code, 200)
        data = response.json()
        self.assertEqual(data["status"], "ok")
        self.assertEqual(data["project_status"], STATUS_CLOSED)
        self.project.refresh_from_db()
        self.assertEqual(self.project.status, STATUS_CLOSED)

    def test_create_project_requires_login(self):
        response = self.client.get(reverse("projects:project_create"))
        self.assertEqual(response.status_code, 302)

    def test_create_project(self):
        self.client.login(email="owner@example.com", password="password123")
        response = self.client.post(
            reverse("projects:project_create"),
            {
                "name": "Новый проект",
                "description": "Описание",
                "github_url": "",
                "status": STATUS_OPEN,
            },
        )
        self.assertEqual(response.status_code, 302)
        project = Project.objects.get(name="Новый проект")
        self.assertEqual(project.owner, self.owner)
        self.assertIn(self.owner, project.participants.all())

    def test_skill_remove(self):
        skill = Skill.objects.create(name="Django")
        self.project.skills.add(skill)
        self.client.login(email="owner@example.com", password="password123")
        response = self.client.post(
            reverse(
                "projects:project_skill_remove",
                args=[self.project.id, skill.id],
            )
        )
        self.assertEqual(response.status_code, 200)
        self.assertNotIn(skill, self.project.skills.all())

    def test_owner_cannot_participate_in_own_project(self):
        self.client.login(email="owner@example.com", password="password123")
        response = self.client.post(
            reverse("projects:project_toggle_participate", args=[self.project.id])
        )
        self.assertEqual(response.status_code, 400)

    def test_skill_add_duplicate_returns_added_false(self):
        skill = Skill.objects.create(name="Flask")
        self.project.skills.add(skill)
        self.client.login(email="owner@example.com", password="password123")
        response = self.client.post(
            reverse("projects:project_skill_add", args=[self.project.id]),
            data=f'{{"skill_id": {skill.id}}}',
            content_type="application/json",
        )
        self.assertEqual(response.status_code, 200)
        self.assertFalse(response.json()["added"])

    def test_create_project_rejects_invalid_github(self):
        self.client.login(email="owner@example.com", password="password123")
        response = self.client.post(
            reverse("projects:project_create"),
            {
                "name": "Плохая ссылка",
                "description": "",
                "github_url": "https://gitlab.com/some/repo",
                "status": STATUS_OPEN,
            },
        )
        self.assertEqual(response.status_code, 200)
        self.assertFalse(Project.objects.filter(name="Плохая ссылка").exists())

    def test_skill_name_is_unique(self):
        from django.db import IntegrityError

        Skill.objects.create(name="Rust")
        with self.assertRaises(IntegrityError):
            Skill.objects.create(name="Rust")

    def test_skills_autocomplete_returns_matching_skills(self):
        Skill.objects.create(name="Python")
        Skill.objects.create(name="PostgreSQL")
        Skill.objects.create(name="JavaScript")

        response = self.client.get(reverse("projects:skills_autocomplete"), {"q": "P"})
        self.assertEqual(response.status_code, 200)
        data = response.json()
        names = [item["name"] for item in data]
        self.assertEqual(names, ["PostgreSQL", "Python"])

    def test_skills_autocomplete_limits_to_ten(self):
        for i in range(11):
            Skill.objects.create(name=f"A{i:02d}")

        response = self.client.get(reverse("projects:skills_autocomplete"), {"q": "A"})
        self.assertEqual(response.status_code, 200)
        self.assertEqual(len(response.json()), 10)

    def test_complete_project_denied_for_non_owner(self):
        self.client.login(email="member@example.com", password="password123")
        response = self.client.post(
            reverse("projects:project_complete", args=[self.project.id])
        )
        self.assertEqual(response.status_code, 403)
        self.project.refresh_from_db()
        self.assertEqual(self.project.status, STATUS_OPEN)

    def test_staff_can_edit_foreign_project(self):
        User.objects.create_user(
            email="staff@example.com",
            password="password123",
            name="Стафф",
            surname="Админ",
            phone="+79001110003",
            is_staff=True,
        )
        self.client.login(email="staff@example.com", password="password123")

        response = self.client.get(reverse("projects:project_edit", args=[self.project.id]))
        self.assertEqual(response.status_code, 200)

        response = self.client.post(
            reverse("projects:project_edit", args=[self.project.id]),
            {
                "name": "Обновлено staff-ом",
                "description": "Новое описание",
                "github_url": "",
                "status": STATUS_OPEN,
            },
        )
        self.assertRedirects(
            response,
            reverse("projects:project_detail", args=[self.project.id]),
        )
        self.project.refresh_from_db()
        self.assertEqual(self.project.name, "Обновлено staff-ом")

    def test_non_owner_cannot_edit_project(self):
        self.client.login(email="member@example.com", password="password123")
        response = self.client.get(reverse("projects:project_edit", args=[self.project.id]))
        self.assertRedirects(
            response,
            reverse("projects:project_detail", args=[self.project.id]),
        )

    def test_skill_add_denied_for_non_owner(self):
        self.client.login(email="member@example.com", password="password123")
        response = self.client.post(
            reverse("projects:project_skill_add", args=[self.project.id]),
            data='{"name": "Vue"}',
            content_type="application/json",
        )
        self.assertEqual(response.status_code, 403)
        self.assertFalse(Skill.objects.filter(name="Vue").exists())
