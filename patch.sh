CURRENT=$(mvn help:evaluate -Dexpression=project.version -q -DforceStdout)

IFS='.' read -r MAJOR MINOR PATCH <<< "$CURRENT"

NEW_VERSION="$MAJOR.$MINOR.$((PATCH+1))"

mvn versions:set -DnewVersion=$NEW_VERSION versions:commit

git add .

git commit -m $NEW_VERSION