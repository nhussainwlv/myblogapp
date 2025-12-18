package com.myblogapp.id2365963;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    
    // Database Info
    private static final String DATABASE_NAME = "BlogMessages.db";
    private static final int DATABASE_VERSION = 1;
    
    // Table Names
    private static final String TABLE_MESSAGES = "messages";
    
    // Messages Table Columns
    private static final String KEY_ID = "id";
    private static final String KEY_TITLE = "title";
    private static final String KEY_CONTENT = "content";
    private static final String KEY_IMAGE_PATH = "image_path";
    private static final String KEY_TIMESTAMP = "timestamp";
    private static final String KEY_TAGS = "tags";
    
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }
    
    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_MESSAGES_TABLE = "CREATE TABLE " + TABLE_MESSAGES +
                "(" +
                KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                KEY_TITLE + " TEXT NOT NULL," +
                KEY_CONTENT + " TEXT NOT NULL," +
                KEY_IMAGE_PATH + " TEXT," +
                KEY_TIMESTAMP + " INTEGER NOT NULL," +
                KEY_TAGS + " TEXT" +
                ")";
        
        db.execSQL(CREATE_MESSAGES_TABLE);
    }
    
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MESSAGES);
        onCreate(db);
    }
    
    // Add new message
    public long addMessage(Message message) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(KEY_TITLE, message.getTitle());
        values.put(KEY_CONTENT, message.getContent());
        values.put(KEY_IMAGE_PATH, message.getImagePath());
        values.put(KEY_TIMESTAMP, message.getTimestamp());
        values.put(KEY_TAGS, message.getTags());
        
        long id = db.insert(TABLE_MESSAGES, null, values);
        db.close();
        return id;
    }
    
    // Get single message
    public Message getMessage(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_MESSAGES,
                new String[]{KEY_ID, KEY_TITLE, KEY_CONTENT, KEY_IMAGE_PATH, KEY_TIMESTAMP, KEY_TAGS},
                KEY_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null, null);
        
        if (cursor != null && cursor.moveToFirst()) {
            Message message = new Message();
            message.setId(cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)));
            message.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TITLE)));
            message.setContent(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONTENT)));
            message.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_PATH)));
            message.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(KEY_TIMESTAMP)));
            message.setTags(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TAGS)));
            
            cursor.close();
            db.close();
            return message;
        }
        
        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return null;
    }
    
    // Get all messages
    public List<Message> getAllMessages() {
        List<Message> messageList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_MESSAGES + " ORDER BY " + KEY_TIMESTAMP + " DESC";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        
        if (cursor.moveToFirst()) {
            do {
                Message message = new Message();
                message.setId(cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)));
                message.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TITLE)));
                message.setContent(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONTENT)));
                message.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_PATH)));
                message.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(KEY_TIMESTAMP)));
                message.setTags(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TAGS)));
                
                messageList.add(message);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return messageList;
    }
    
    // Update message
    public int updateMessage(Message message) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        ContentValues values = new ContentValues();
        values.put(KEY_TITLE, message.getTitle());
        values.put(KEY_CONTENT, message.getContent());
        values.put(KEY_IMAGE_PATH, message.getImagePath());
        values.put(KEY_TAGS, message.getTags());
        
        int result = db.update(TABLE_MESSAGES, values, KEY_ID + " = ?",
                new String[]{String.valueOf(message.getId())});
        db.close();
        return result;
    }
    
    // Delete message
    public void deleteMessage(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_MESSAGES, KEY_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }
    
    // Delete multiple messages
    public void deleteMessages(List<Long> messageIds) {
        SQLiteDatabase db = this.getWritableDatabase();
        
        StringBuilder whereClause = new StringBuilder();
        whereClause.append(KEY_ID).append(" IN (");
        for (int i = 0; i < messageIds.size(); i++) {
            whereClause.append("?");
            if (i < messageIds.size() - 1) {
                whereClause.append(",");
            }
        }
        whereClause.append(")");
        
        String[] whereArgs = new String[messageIds.size()];
        for (int i = 0; i < messageIds.size(); i++) {
            whereArgs[i] = String.valueOf(messageIds.get(i));
        }
        
        db.delete(TABLE_MESSAGES, whereClause.toString(), whereArgs);
        db.close();
    }
    
    // Search messages
    public List<Message> searchMessages(String searchText) {
        List<Message> messageList = new ArrayList<>();
        
        String selectQuery = "SELECT * FROM " + TABLE_MESSAGES + 
                " WHERE " + KEY_TITLE + " LIKE ? OR " + KEY_CONTENT + " LIKE ? OR " + KEY_TAGS + " LIKE ?" +
                " ORDER BY " + KEY_TIMESTAMP + " DESC";
        
        String searchPattern = "%" + searchText + "%";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{searchPattern, searchPattern, searchPattern});
        
        if (cursor.moveToFirst()) {
            do {
                Message message = new Message();
                message.setId(cursor.getLong(cursor.getColumnIndexOrThrow(KEY_ID)));
                message.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TITLE)));
                message.setContent(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CONTENT)));
                message.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow(KEY_IMAGE_PATH)));
                message.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow(KEY_TIMESTAMP)));
                message.setTags(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TAGS)));
                
                messageList.add(message);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return messageList;
    }
    
    // Get message count
    public int getMessageCount() {
        String countQuery = "SELECT * FROM " + TABLE_MESSAGES;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }
}