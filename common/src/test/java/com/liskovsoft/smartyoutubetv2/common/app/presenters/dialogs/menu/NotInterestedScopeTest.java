package com.liskovsoft.smartyoutubetv2.common.app.presenters.dialogs.menu;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.VideoGroup;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * MEETUBE(issue #316): the "Not interested" menu row appears on the watch page's related videos,
 * as in YouTube. It stays off every other list a video card can come from.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28, manifest = Config.NONE, application = android.app.Application.class)
public class NotInterestedScopeTest {
    @Test
    public void relatedVideosOnTheWatchPageGetIt() {
        assertTrue(VideoMenuPresenter.notInterestedApplies(video(MediaGroup.TYPE_SUGGESTIONS)));
    }

    @Test
    public void homeAndShortsStillGetIt() {
        assertTrue(VideoMenuPresenter.notInterestedApplies(video(MediaGroup.TYPE_HOME)));
        assertTrue(VideoMenuPresenter.notInterestedApplies(video(MediaGroup.TYPE_SHORTS)));
    }

    @Test
    public void aPlaylistChannelOrSearchDoesNotGetIt() {
        assertFalse(VideoMenuPresenter.notInterestedApplies(video(MediaGroup.TYPE_USER_PLAYLISTS)));
        assertFalse(VideoMenuPresenter.notInterestedApplies(video(MediaGroup.TYPE_CHANNEL_UPLOADS)));
        assertFalse(VideoMenuPresenter.notInterestedApplies(video(MediaGroup.TYPE_SEARCH)));
        assertFalse(VideoMenuPresenter.notInterestedApplies(video(MediaGroup.TYPE_HISTORY)));
        assertFalse(VideoMenuPresenter.notInterestedApplies(video(MediaGroup.TYPE_SUBSCRIPTIONS)));
        assertFalse(VideoMenuPresenter.notInterestedApplies(video(MediaGroup.TYPE_PLAYBACK_QUEUE)));
    }

    private Video video(int groupType) {
        Video video = new Video();
        VideoGroup group = new VideoGroup();
        group.setType(groupType);
        video.setGroup(group);
        return video;
    }
}