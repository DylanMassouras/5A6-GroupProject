-- Deleting the chat from a BEFORE DELETE trigger fires the chat_group_id "on delete set null"
-- update on the very row being deleted (error 27000). Run it after the delete instead.
drop trigger sessions_delete_unused_chat on public.sessions;

create trigger sessions_delete_unused_chat
after delete on public.sessions
for each row execute function duofinder_private.delete_unused_session_chat();
