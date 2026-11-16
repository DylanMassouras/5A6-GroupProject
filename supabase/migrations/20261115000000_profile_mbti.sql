-- Add the existing app's optional MBTI preference to the shared profile table.
-- The existing auth.users foreign key, grants and owner-only write policies remain in place.
alter table public.profiles add column if not exists mbti text;

-- The original profile migration grants writes per column, so a new column needs
-- its own grant. Existing row policies still limit writes to auth.uid() = id.
grant insert (mbti), update (mbti) on public.profiles to authenticated;
