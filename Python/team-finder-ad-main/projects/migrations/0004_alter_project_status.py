from django.db import migrations, models

import projects.constants
from team_finder.constants import PROJECT_STATUS_MAX_LENGTH


class Migration(migrations.Migration):

    dependencies = [
        ("projects", "0003_skill_name_unique"),
    ]

    operations = [
        migrations.AlterField(
            model_name="project",
            name="status",
            field=models.CharField(
                choices=projects.constants.PROJECT_STATUS_CHOICES,
                default=projects.constants.STATUS_OPEN,
                max_length=PROJECT_STATUS_MAX_LENGTH,
            ),
        ),
    ]
