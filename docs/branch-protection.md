# Əsas Budaq Qorunması (Branch Protection) Təlimatı

Tələblər sənədinə uyğun olaraq əsas budaq (`main`) qorunmalı, birbaşa `push` qadağan edilməli, ən azı **1 təsdiq (approval)** və **yaşıl CI** tələb olunmalıdır.

## GitHub UI üzərindən aktivləşdirmə

1. Repozitoriyada **Settings → Branches → Add branch protection rule** bölməsinə keçin.
2. **Branch name pattern**: `main` yazın.
3. Aşağıdakı seçimləri işarələyin:
   - **Require a pull request before merging**
     - **Require approvals**: `1`
     - **Dismiss stale pull request approvals when new commits are pushed**
   - **Require status checks to pass before merging**
     - **Require branches to be up to date before merging**
     - Tələb olunan yoxlamalar: `Lint, Unit Tests & Coverage`, `Container Build & Healthcheck`, `Semgrep SAST`, `Trivy Security Scan`
   - **Do not allow bypassing the above settings** (istəyə bağlı: adminlər üçün də məcburi etmək).
4. **Create / Save changes** düyməsini sıxın.

## Komanda üzvləri və müəllimin əlavə edilməsi

- **Settings → Collaborators → Add people** bölməsindən komanda üzvlərini (`anarftliyev@gmail.com` və s.) və müəllimi əməkdaş kimi əlavə edin.

## `gh` CLI ilə avtomatik tətbiq (əməkdaşlar əlavə edildikdən sonra)

```bash
gh api -X PUT repos/Ilafar/Butabu-Mobile-App/branches/main/protection \
  -H "Accept: application/vnd.github+json" \
  --input - <<'EOF'
{
  "required_status_checks": {
    "strict": true,
    "contexts": [
      "Lint, Unit Tests & Coverage",
      "Container Build & Healthcheck",
      "Semgrep SAST",
      "Trivy Security Scan"
    ]
  },
  "enforce_admins": false,
  "required_pull_request_reviews": {
    "required_approving_review_count": 1,
    "dismiss_stale_reviews": true
  },
  "restrictions": null
}
EOF
```
