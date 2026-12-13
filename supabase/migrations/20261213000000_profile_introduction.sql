-- Only the text approved by the player is part of their public profile.
alter table public.profiles add column if not exists introduction text
    check (char_length(introduction) <= 280);

-- Existing row policies still restrict writes to the profile owner.
grant insert (introduction), update (introduction) on public.profiles to authenticated;
