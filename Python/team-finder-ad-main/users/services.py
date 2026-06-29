from django.core.paginator import Paginator

from team_finder.constants import ITEMS_PER_PAGE


def paginate(queryset, request, per_page=ITEMS_PER_PAGE):
    pager = Paginator(queryset, per_page)
    return pager.get_page(request.GET.get("page"))
