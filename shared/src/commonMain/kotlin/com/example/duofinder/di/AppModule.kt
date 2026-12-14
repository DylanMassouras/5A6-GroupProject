package com.example.duofinder.di

import com.example.duofinder.BuildKonfig
import com.example.duofinder.data.game.GameRepository
import com.example.duofinder.data.game.GameRepositorySupabase
import com.example.duofinder.data.friend.FriendshipRepository
import com.example.duofinder.data.friend.FriendshipRepositorySupabase
import com.example.duofinder.data.group.GroupRepository
import com.example.duofinder.data.group.GroupRepositorySupabase
import com.example.duofinder.auth.AuthRepository
import com.example.duofinder.auth.AuthRepositorySupabase
import com.example.duofinder.data.block.BlockRepositorySupabase
import com.example.duofinder.data.profile.ProfileRepository
import com.example.duofinder.data.profile.ProfileRepositorySupabase
import com.example.duofinder.data.request.JoinRequestRepository
import com.example.duofinder.data.request.JoinRequestRepositorySupabase
import com.example.duofinder.data.session.SessionRepository
import com.example.duofinder.data.session.SessionRepositorySupabase
import com.example.duofinder.data.session.SessionMemberRepository
import com.example.duofinder.data.session.SessionMemberRepositorySupabase
import com.example.duofinder.data.session.SessionRealtime
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

/** Creates one shared Supabase client and lazily wires repositories and realtime listeners to it. */
object AppModule {
    val sessionRealtime: SessionRealtime by lazy {
        SessionRealtime(supabase)
    }

    val supabase: SupabaseClient by lazy {
        check(
            BuildKonfig.SUPABASE_URL.isNotBlank() &&
                BuildKonfig.SUPABASE_PUBLISHABLE_KEY.isNotBlank()
        ) {
            "Supabase settings are missing."
        }

        createSupabaseClient(
            supabaseUrl = BuildKonfig.SUPABASE_URL,
            supabaseKey = BuildKonfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            install(Auth)
            install(Functions)
            install(Postgrest)
            install(Realtime)
            install(Functions)
        }
    }

    val gameRepository: GameRepository by lazy {
        GameRepositorySupabase(supabase)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositorySupabase(supabase)
    }

    val profileRepository: ProfileRepository by lazy {
        ProfileRepositorySupabase(supabase)
    }

    val sessionRepository: SessionRepository by lazy {
        SessionRepositorySupabase(supabase)
    }

    val joinRequestRepository: JoinRequestRepository by lazy {
        JoinRequestRepositorySupabase(supabase)
    }

    val sessionMemberRepository: SessionMemberRepository by lazy {
        SessionMemberRepositorySupabase(supabase)
    }

    val friendshipRepository: FriendshipRepository by lazy {
        FriendshipRepositorySupabase(supabase)
    }

    val publicFriendsRepository: com.example.duofinder.data.friend.PublicFriendsRepository by lazy {
        com.example.duofinder.data.friend.PublicFriendsRepositorySupabase(supabase)
    }

    val presenceRepository: com.example.duofinder.data.presence.PresenceRepository by lazy {
        com.example.duofinder.data.presence.PresenceRepositorySupabase(supabase)
    }

    val groupRepository: GroupRepository by lazy {
        GroupRepositorySupabase(supabase)
    }

    val groupMessageRepository: com.example.duofinder.data.group.GroupMessageRepository by lazy {
        com.example.duofinder.data.group.GroupMessageRepositorySupabase(supabase)
    }

    val sessionEventRepository: com.example.duofinder.data.session.SessionEventRepository by lazy {
        com.example.duofinder.data.session.SessionEventRepositorySupabase(supabase)
    }

    val reportRepository: com.example.duofinder.data.report.ReportRepository by lazy {
        com.example.duofinder.data.report.ReportRepositorySupabase(supabase)
    }

    val sessionTeamRepository: com.example.duofinder.data.session.SessionTeamRepository by lazy {
        com.example.duofinder.data.session.SessionTeamRepositorySupabase(supabase)
    }

    val availabilityRepository: com.example.duofinder.data.availability.AvailabilityRepository by lazy {
        com.example.duofinder.data.availability.AvailabilityRepositorySupabase(supabase)
    }

    val schedulingAssistant: com.example.duofinder.data.availability.SchedulingAssistant by lazy {
        com.example.duofinder.data.availability.GeminiSchedulingAssistant(supabase)
    }

    val blockRepository: com.example.duofinder.data.block.BlockRepository by lazy {
        BlockRepositorySupabase(supabase)
    }
}
