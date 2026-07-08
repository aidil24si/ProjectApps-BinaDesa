package com.example.projectapps.favorite;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ForumMessageDao {
    @Query("SELECT * FROM forum_messages ORDER BY id DESC")
    List<ForumMessageEntity> getAllMessages();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertMessage(ForumMessageEntity message);

    @Query("UPDATE forum_messages SET status = :newStatus WHERE id = :messageId")
    void updateStatus(int messageId, String newStatus);

    @Query("DELETE FROM forum_messages WHERE id = :messageId")
    void deleteById(int messageId);
}
