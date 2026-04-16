package com.weicijia.studyenglish.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class VocabDao_Impl implements VocabDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<VocabItemEntity> __insertionAdapterOfVocabItemEntity;

  private final EntityDeletionOrUpdateAdapter<VocabItemEntity> __updateAdapterOfVocabItemEntity;

  private final SharedSQLiteStatement __preparedStmtOfAcceptItem;

  private final SharedSQLiteStatement __preparedStmtOfAcceptAllItems;

  private final SharedSQLiteStatement __preparedStmtOfUpdateFavorite;

  private final SharedSQLiteStatement __preparedStmtOfMarkDeleted;

  private final SharedSQLiteStatement __preparedStmtOfDeleteItemsForCourse;

  private final SharedSQLiteStatement __preparedStmtOfDeleteDraftItemsForCourse;

  public VocabDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfVocabItemEntity = new EntityInsertionAdapter<VocabItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `vocab_items` (`id`,`courseId`,`term`,`normalizedTerm`,`translation`,`alternativeTranslation`,`ipa`,`partOfSpeech`,`grammarHint`,`exampleSentence`,`sourceLine`,`parseConfidence`,`isFavorite`,`isAccepted`,`isDeleted`,`learningState`,`rememberCount`,`forgetCount`,`dueAt`,`lastReviewedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final VocabItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getCourseId());
        statement.bindString(3, entity.getTerm());
        statement.bindString(4, entity.getNormalizedTerm());
        statement.bindString(5, entity.getTranslation());
        statement.bindString(6, entity.getAlternativeTranslation());
        statement.bindString(7, entity.getIpa());
        statement.bindString(8, entity.getPartOfSpeech());
        statement.bindString(9, entity.getGrammarHint());
        statement.bindString(10, entity.getExampleSentence());
        statement.bindString(11, entity.getSourceLine());
        statement.bindDouble(12, entity.getParseConfidence());
        final int _tmp = entity.isFavorite() ? 1 : 0;
        statement.bindLong(13, _tmp);
        final int _tmp_1 = entity.isAccepted() ? 1 : 0;
        statement.bindLong(14, _tmp_1);
        final int _tmp_2 = entity.isDeleted() ? 1 : 0;
        statement.bindLong(15, _tmp_2);
        statement.bindString(16, entity.getLearningState());
        statement.bindLong(17, entity.getRememberCount());
        statement.bindLong(18, entity.getForgetCount());
        statement.bindLong(19, entity.getDueAt());
        statement.bindLong(20, entity.getLastReviewedAt());
      }
    };
    this.__updateAdapterOfVocabItemEntity = new EntityDeletionOrUpdateAdapter<VocabItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `vocab_items` SET `id` = ?,`courseId` = ?,`term` = ?,`normalizedTerm` = ?,`translation` = ?,`alternativeTranslation` = ?,`ipa` = ?,`partOfSpeech` = ?,`grammarHint` = ?,`exampleSentence` = ?,`sourceLine` = ?,`parseConfidence` = ?,`isFavorite` = ?,`isAccepted` = ?,`isDeleted` = ?,`learningState` = ?,`rememberCount` = ?,`forgetCount` = ?,`dueAt` = ?,`lastReviewedAt` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final VocabItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getCourseId());
        statement.bindString(3, entity.getTerm());
        statement.bindString(4, entity.getNormalizedTerm());
        statement.bindString(5, entity.getTranslation());
        statement.bindString(6, entity.getAlternativeTranslation());
        statement.bindString(7, entity.getIpa());
        statement.bindString(8, entity.getPartOfSpeech());
        statement.bindString(9, entity.getGrammarHint());
        statement.bindString(10, entity.getExampleSentence());
        statement.bindString(11, entity.getSourceLine());
        statement.bindDouble(12, entity.getParseConfidence());
        final int _tmp = entity.isFavorite() ? 1 : 0;
        statement.bindLong(13, _tmp);
        final int _tmp_1 = entity.isAccepted() ? 1 : 0;
        statement.bindLong(14, _tmp_1);
        final int _tmp_2 = entity.isDeleted() ? 1 : 0;
        statement.bindLong(15, _tmp_2);
        statement.bindString(16, entity.getLearningState());
        statement.bindLong(17, entity.getRememberCount());
        statement.bindLong(18, entity.getForgetCount());
        statement.bindLong(19, entity.getDueAt());
        statement.bindLong(20, entity.getLastReviewedAt());
        statement.bindLong(21, entity.getId());
      }
    };
    this.__preparedStmtOfAcceptItem = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE vocab_items SET isAccepted = 1 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfAcceptAllItems = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE vocab_items SET isAccepted = 1 WHERE courseId = ? AND isDeleted = 0";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateFavorite = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE vocab_items SET isFavorite = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfMarkDeleted = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE vocab_items SET isDeleted = 1 WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteItemsForCourse = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM vocab_items WHERE courseId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteDraftItemsForCourse = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM vocab_items WHERE courseId = ? AND isAccepted = 0";
        return _query;
      }
    };
  }

  @Override
  public Object insertItems(final List<VocabItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfVocabItemEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateItem(final VocabItemEntity item,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfVocabItemEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object acceptItem(final long itemId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfAcceptItem.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, itemId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfAcceptItem.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object acceptAllItems(final long courseId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfAcceptAllItems.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, courseId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfAcceptAllItems.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateFavorite(final long itemId, final boolean isFavorite,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateFavorite.acquire();
        int _argIndex = 1;
        final int _tmp = isFavorite ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, itemId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateFavorite.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object markDeleted(final long itemId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkDeleted.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, itemId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfMarkDeleted.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteItemsForCourse(final long courseId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteItemsForCourse.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, courseId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteItemsForCourse.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteDraftItemsForCourse(final long courseId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteDraftItemsForCourse.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, courseId);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteDraftItemsForCourse.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<VocabItemEntity>> observeDraftItems(final long courseId) {
    final String _sql = "SELECT * FROM vocab_items WHERE courseId = ? AND isDeleted = 0 AND isAccepted = 0 ORDER BY parseConfidence DESC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, courseId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vocab_items"}, new Callable<List<VocabItemEntity>>() {
      @Override
      @NonNull
      public List<VocabItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCourseId = CursorUtil.getColumnIndexOrThrow(_cursor, "courseId");
          final int _cursorIndexOfTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "term");
          final int _cursorIndexOfNormalizedTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "normalizedTerm");
          final int _cursorIndexOfTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "translation");
          final int _cursorIndexOfAlternativeTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeTranslation");
          final int _cursorIndexOfIpa = CursorUtil.getColumnIndexOrThrow(_cursor, "ipa");
          final int _cursorIndexOfPartOfSpeech = CursorUtil.getColumnIndexOrThrow(_cursor, "partOfSpeech");
          final int _cursorIndexOfGrammarHint = CursorUtil.getColumnIndexOrThrow(_cursor, "grammarHint");
          final int _cursorIndexOfExampleSentence = CursorUtil.getColumnIndexOrThrow(_cursor, "exampleSentence");
          final int _cursorIndexOfSourceLine = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceLine");
          final int _cursorIndexOfParseConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "parseConfidence");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsAccepted = CursorUtil.getColumnIndexOrThrow(_cursor, "isAccepted");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfLearningState = CursorUtil.getColumnIndexOrThrow(_cursor, "learningState");
          final int _cursorIndexOfRememberCount = CursorUtil.getColumnIndexOrThrow(_cursor, "rememberCount");
          final int _cursorIndexOfForgetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "forgetCount");
          final int _cursorIndexOfDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "dueAt");
          final int _cursorIndexOfLastReviewedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReviewedAt");
          final List<VocabItemEntity> _result = new ArrayList<VocabItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VocabItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpCourseId;
            _tmpCourseId = _cursor.getLong(_cursorIndexOfCourseId);
            final String _tmpTerm;
            _tmpTerm = _cursor.getString(_cursorIndexOfTerm);
            final String _tmpNormalizedTerm;
            _tmpNormalizedTerm = _cursor.getString(_cursorIndexOfNormalizedTerm);
            final String _tmpTranslation;
            _tmpTranslation = _cursor.getString(_cursorIndexOfTranslation);
            final String _tmpAlternativeTranslation;
            _tmpAlternativeTranslation = _cursor.getString(_cursorIndexOfAlternativeTranslation);
            final String _tmpIpa;
            _tmpIpa = _cursor.getString(_cursorIndexOfIpa);
            final String _tmpPartOfSpeech;
            _tmpPartOfSpeech = _cursor.getString(_cursorIndexOfPartOfSpeech);
            final String _tmpGrammarHint;
            _tmpGrammarHint = _cursor.getString(_cursorIndexOfGrammarHint);
            final String _tmpExampleSentence;
            _tmpExampleSentence = _cursor.getString(_cursorIndexOfExampleSentence);
            final String _tmpSourceLine;
            _tmpSourceLine = _cursor.getString(_cursorIndexOfSourceLine);
            final double _tmpParseConfidence;
            _tmpParseConfidence = _cursor.getDouble(_cursorIndexOfParseConfidence);
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            final boolean _tmpIsAccepted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsAccepted);
            _tmpIsAccepted = _tmp_1 != 0;
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final String _tmpLearningState;
            _tmpLearningState = _cursor.getString(_cursorIndexOfLearningState);
            final int _tmpRememberCount;
            _tmpRememberCount = _cursor.getInt(_cursorIndexOfRememberCount);
            final int _tmpForgetCount;
            _tmpForgetCount = _cursor.getInt(_cursorIndexOfForgetCount);
            final long _tmpDueAt;
            _tmpDueAt = _cursor.getLong(_cursorIndexOfDueAt);
            final long _tmpLastReviewedAt;
            _tmpLastReviewedAt = _cursor.getLong(_cursorIndexOfLastReviewedAt);
            _item = new VocabItemEntity(_tmpId,_tmpCourseId,_tmpTerm,_tmpNormalizedTerm,_tmpTranslation,_tmpAlternativeTranslation,_tmpIpa,_tmpPartOfSpeech,_tmpGrammarHint,_tmpExampleSentence,_tmpSourceLine,_tmpParseConfidence,_tmpIsFavorite,_tmpIsAccepted,_tmpIsDeleted,_tmpLearningState,_tmpRememberCount,_tmpForgetCount,_tmpDueAt,_tmpLastReviewedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getDraftItems(final long courseId,
      final Continuation<? super List<VocabItemEntity>> $completion) {
    final String _sql = "SELECT * FROM vocab_items WHERE courseId = ? AND isDeleted = 0 AND isAccepted = 0 ORDER BY parseConfidence DESC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, courseId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<VocabItemEntity>>() {
      @Override
      @NonNull
      public List<VocabItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCourseId = CursorUtil.getColumnIndexOrThrow(_cursor, "courseId");
          final int _cursorIndexOfTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "term");
          final int _cursorIndexOfNormalizedTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "normalizedTerm");
          final int _cursorIndexOfTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "translation");
          final int _cursorIndexOfAlternativeTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeTranslation");
          final int _cursorIndexOfIpa = CursorUtil.getColumnIndexOrThrow(_cursor, "ipa");
          final int _cursorIndexOfPartOfSpeech = CursorUtil.getColumnIndexOrThrow(_cursor, "partOfSpeech");
          final int _cursorIndexOfGrammarHint = CursorUtil.getColumnIndexOrThrow(_cursor, "grammarHint");
          final int _cursorIndexOfExampleSentence = CursorUtil.getColumnIndexOrThrow(_cursor, "exampleSentence");
          final int _cursorIndexOfSourceLine = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceLine");
          final int _cursorIndexOfParseConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "parseConfidence");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsAccepted = CursorUtil.getColumnIndexOrThrow(_cursor, "isAccepted");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfLearningState = CursorUtil.getColumnIndexOrThrow(_cursor, "learningState");
          final int _cursorIndexOfRememberCount = CursorUtil.getColumnIndexOrThrow(_cursor, "rememberCount");
          final int _cursorIndexOfForgetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "forgetCount");
          final int _cursorIndexOfDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "dueAt");
          final int _cursorIndexOfLastReviewedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReviewedAt");
          final List<VocabItemEntity> _result = new ArrayList<VocabItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VocabItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpCourseId;
            _tmpCourseId = _cursor.getLong(_cursorIndexOfCourseId);
            final String _tmpTerm;
            _tmpTerm = _cursor.getString(_cursorIndexOfTerm);
            final String _tmpNormalizedTerm;
            _tmpNormalizedTerm = _cursor.getString(_cursorIndexOfNormalizedTerm);
            final String _tmpTranslation;
            _tmpTranslation = _cursor.getString(_cursorIndexOfTranslation);
            final String _tmpAlternativeTranslation;
            _tmpAlternativeTranslation = _cursor.getString(_cursorIndexOfAlternativeTranslation);
            final String _tmpIpa;
            _tmpIpa = _cursor.getString(_cursorIndexOfIpa);
            final String _tmpPartOfSpeech;
            _tmpPartOfSpeech = _cursor.getString(_cursorIndexOfPartOfSpeech);
            final String _tmpGrammarHint;
            _tmpGrammarHint = _cursor.getString(_cursorIndexOfGrammarHint);
            final String _tmpExampleSentence;
            _tmpExampleSentence = _cursor.getString(_cursorIndexOfExampleSentence);
            final String _tmpSourceLine;
            _tmpSourceLine = _cursor.getString(_cursorIndexOfSourceLine);
            final double _tmpParseConfidence;
            _tmpParseConfidence = _cursor.getDouble(_cursorIndexOfParseConfidence);
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            final boolean _tmpIsAccepted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsAccepted);
            _tmpIsAccepted = _tmp_1 != 0;
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final String _tmpLearningState;
            _tmpLearningState = _cursor.getString(_cursorIndexOfLearningState);
            final int _tmpRememberCount;
            _tmpRememberCount = _cursor.getInt(_cursorIndexOfRememberCount);
            final int _tmpForgetCount;
            _tmpForgetCount = _cursor.getInt(_cursorIndexOfForgetCount);
            final long _tmpDueAt;
            _tmpDueAt = _cursor.getLong(_cursorIndexOfDueAt);
            final long _tmpLastReviewedAt;
            _tmpLastReviewedAt = _cursor.getLong(_cursorIndexOfLastReviewedAt);
            _item = new VocabItemEntity(_tmpId,_tmpCourseId,_tmpTerm,_tmpNormalizedTerm,_tmpTranslation,_tmpAlternativeTranslation,_tmpIpa,_tmpPartOfSpeech,_tmpGrammarHint,_tmpExampleSentence,_tmpSourceLine,_tmpParseConfidence,_tmpIsFavorite,_tmpIsAccepted,_tmpIsDeleted,_tmpLearningState,_tmpRememberCount,_tmpForgetCount,_tmpDueAt,_tmpLastReviewedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<VocabItemEntity>> observeAcceptedItems(final long courseId) {
    final String _sql = "SELECT * FROM vocab_items WHERE courseId = ? AND isDeleted = 0 AND isAccepted = 1 ORDER BY term ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, courseId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vocab_items"}, new Callable<List<VocabItemEntity>>() {
      @Override
      @NonNull
      public List<VocabItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCourseId = CursorUtil.getColumnIndexOrThrow(_cursor, "courseId");
          final int _cursorIndexOfTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "term");
          final int _cursorIndexOfNormalizedTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "normalizedTerm");
          final int _cursorIndexOfTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "translation");
          final int _cursorIndexOfAlternativeTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeTranslation");
          final int _cursorIndexOfIpa = CursorUtil.getColumnIndexOrThrow(_cursor, "ipa");
          final int _cursorIndexOfPartOfSpeech = CursorUtil.getColumnIndexOrThrow(_cursor, "partOfSpeech");
          final int _cursorIndexOfGrammarHint = CursorUtil.getColumnIndexOrThrow(_cursor, "grammarHint");
          final int _cursorIndexOfExampleSentence = CursorUtil.getColumnIndexOrThrow(_cursor, "exampleSentence");
          final int _cursorIndexOfSourceLine = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceLine");
          final int _cursorIndexOfParseConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "parseConfidence");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsAccepted = CursorUtil.getColumnIndexOrThrow(_cursor, "isAccepted");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfLearningState = CursorUtil.getColumnIndexOrThrow(_cursor, "learningState");
          final int _cursorIndexOfRememberCount = CursorUtil.getColumnIndexOrThrow(_cursor, "rememberCount");
          final int _cursorIndexOfForgetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "forgetCount");
          final int _cursorIndexOfDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "dueAt");
          final int _cursorIndexOfLastReviewedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReviewedAt");
          final List<VocabItemEntity> _result = new ArrayList<VocabItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VocabItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpCourseId;
            _tmpCourseId = _cursor.getLong(_cursorIndexOfCourseId);
            final String _tmpTerm;
            _tmpTerm = _cursor.getString(_cursorIndexOfTerm);
            final String _tmpNormalizedTerm;
            _tmpNormalizedTerm = _cursor.getString(_cursorIndexOfNormalizedTerm);
            final String _tmpTranslation;
            _tmpTranslation = _cursor.getString(_cursorIndexOfTranslation);
            final String _tmpAlternativeTranslation;
            _tmpAlternativeTranslation = _cursor.getString(_cursorIndexOfAlternativeTranslation);
            final String _tmpIpa;
            _tmpIpa = _cursor.getString(_cursorIndexOfIpa);
            final String _tmpPartOfSpeech;
            _tmpPartOfSpeech = _cursor.getString(_cursorIndexOfPartOfSpeech);
            final String _tmpGrammarHint;
            _tmpGrammarHint = _cursor.getString(_cursorIndexOfGrammarHint);
            final String _tmpExampleSentence;
            _tmpExampleSentence = _cursor.getString(_cursorIndexOfExampleSentence);
            final String _tmpSourceLine;
            _tmpSourceLine = _cursor.getString(_cursorIndexOfSourceLine);
            final double _tmpParseConfidence;
            _tmpParseConfidence = _cursor.getDouble(_cursorIndexOfParseConfidence);
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            final boolean _tmpIsAccepted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsAccepted);
            _tmpIsAccepted = _tmp_1 != 0;
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final String _tmpLearningState;
            _tmpLearningState = _cursor.getString(_cursorIndexOfLearningState);
            final int _tmpRememberCount;
            _tmpRememberCount = _cursor.getInt(_cursorIndexOfRememberCount);
            final int _tmpForgetCount;
            _tmpForgetCount = _cursor.getInt(_cursorIndexOfForgetCount);
            final long _tmpDueAt;
            _tmpDueAt = _cursor.getLong(_cursorIndexOfDueAt);
            final long _tmpLastReviewedAt;
            _tmpLastReviewedAt = _cursor.getLong(_cursorIndexOfLastReviewedAt);
            _item = new VocabItemEntity(_tmpId,_tmpCourseId,_tmpTerm,_tmpNormalizedTerm,_tmpTranslation,_tmpAlternativeTranslation,_tmpIpa,_tmpPartOfSpeech,_tmpGrammarHint,_tmpExampleSentence,_tmpSourceLine,_tmpParseConfidence,_tmpIsFavorite,_tmpIsAccepted,_tmpIsDeleted,_tmpLearningState,_tmpRememberCount,_tmpForgetCount,_tmpDueAt,_tmpLastReviewedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<VocabItemEntity>> observeFavoriteItems() {
    final String _sql = "SELECT * FROM vocab_items WHERE isDeleted = 0 AND isAccepted = 1 AND isFavorite = 1 ORDER BY term COLLATE NOCASE ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vocab_items"}, new Callable<List<VocabItemEntity>>() {
      @Override
      @NonNull
      public List<VocabItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCourseId = CursorUtil.getColumnIndexOrThrow(_cursor, "courseId");
          final int _cursorIndexOfTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "term");
          final int _cursorIndexOfNormalizedTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "normalizedTerm");
          final int _cursorIndexOfTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "translation");
          final int _cursorIndexOfAlternativeTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeTranslation");
          final int _cursorIndexOfIpa = CursorUtil.getColumnIndexOrThrow(_cursor, "ipa");
          final int _cursorIndexOfPartOfSpeech = CursorUtil.getColumnIndexOrThrow(_cursor, "partOfSpeech");
          final int _cursorIndexOfGrammarHint = CursorUtil.getColumnIndexOrThrow(_cursor, "grammarHint");
          final int _cursorIndexOfExampleSentence = CursorUtil.getColumnIndexOrThrow(_cursor, "exampleSentence");
          final int _cursorIndexOfSourceLine = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceLine");
          final int _cursorIndexOfParseConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "parseConfidence");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsAccepted = CursorUtil.getColumnIndexOrThrow(_cursor, "isAccepted");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfLearningState = CursorUtil.getColumnIndexOrThrow(_cursor, "learningState");
          final int _cursorIndexOfRememberCount = CursorUtil.getColumnIndexOrThrow(_cursor, "rememberCount");
          final int _cursorIndexOfForgetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "forgetCount");
          final int _cursorIndexOfDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "dueAt");
          final int _cursorIndexOfLastReviewedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReviewedAt");
          final List<VocabItemEntity> _result = new ArrayList<VocabItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VocabItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpCourseId;
            _tmpCourseId = _cursor.getLong(_cursorIndexOfCourseId);
            final String _tmpTerm;
            _tmpTerm = _cursor.getString(_cursorIndexOfTerm);
            final String _tmpNormalizedTerm;
            _tmpNormalizedTerm = _cursor.getString(_cursorIndexOfNormalizedTerm);
            final String _tmpTranslation;
            _tmpTranslation = _cursor.getString(_cursorIndexOfTranslation);
            final String _tmpAlternativeTranslation;
            _tmpAlternativeTranslation = _cursor.getString(_cursorIndexOfAlternativeTranslation);
            final String _tmpIpa;
            _tmpIpa = _cursor.getString(_cursorIndexOfIpa);
            final String _tmpPartOfSpeech;
            _tmpPartOfSpeech = _cursor.getString(_cursorIndexOfPartOfSpeech);
            final String _tmpGrammarHint;
            _tmpGrammarHint = _cursor.getString(_cursorIndexOfGrammarHint);
            final String _tmpExampleSentence;
            _tmpExampleSentence = _cursor.getString(_cursorIndexOfExampleSentence);
            final String _tmpSourceLine;
            _tmpSourceLine = _cursor.getString(_cursorIndexOfSourceLine);
            final double _tmpParseConfidence;
            _tmpParseConfidence = _cursor.getDouble(_cursorIndexOfParseConfidence);
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            final boolean _tmpIsAccepted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsAccepted);
            _tmpIsAccepted = _tmp_1 != 0;
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final String _tmpLearningState;
            _tmpLearningState = _cursor.getString(_cursorIndexOfLearningState);
            final int _tmpRememberCount;
            _tmpRememberCount = _cursor.getInt(_cursorIndexOfRememberCount);
            final int _tmpForgetCount;
            _tmpForgetCount = _cursor.getInt(_cursorIndexOfForgetCount);
            final long _tmpDueAt;
            _tmpDueAt = _cursor.getLong(_cursorIndexOfDueAt);
            final long _tmpLastReviewedAt;
            _tmpLastReviewedAt = _cursor.getLong(_cursorIndexOfLastReviewedAt);
            _item = new VocabItemEntity(_tmpId,_tmpCourseId,_tmpTerm,_tmpNormalizedTerm,_tmpTranslation,_tmpAlternativeTranslation,_tmpIpa,_tmpPartOfSpeech,_tmpGrammarHint,_tmpExampleSentence,_tmpSourceLine,_tmpParseConfidence,_tmpIsFavorite,_tmpIsAccepted,_tmpIsDeleted,_tmpLearningState,_tmpRememberCount,_tmpForgetCount,_tmpDueAt,_tmpLastReviewedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<WordOverview>> observeAllAcceptedWordOverviews() {
    final String _sql = "\n"
            + "        SELECT v.id, v.courseId, c.title AS courseTitle, v.term, v.translation, v.alternativeTranslation, v.ipa, v.partOfSpeech, v.isFavorite, v.learningState, v.dueAt\n"
            + "        FROM vocab_items v\n"
            + "        INNER JOIN courses c ON c.id = v.courseId\n"
            + "        WHERE v.isDeleted = 0 AND v.isAccepted = 1\n"
            + "        ORDER BY v.term COLLATE NOCASE ASC\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vocab_items",
        "courses"}, new Callable<List<WordOverview>>() {
      @Override
      @NonNull
      public List<WordOverview> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = 0;
          final int _cursorIndexOfCourseId = 1;
          final int _cursorIndexOfCourseTitle = 2;
          final int _cursorIndexOfTerm = 3;
          final int _cursorIndexOfTranslation = 4;
          final int _cursorIndexOfAlternativeTranslation = 5;
          final int _cursorIndexOfIpa = 6;
          final int _cursorIndexOfPartOfSpeech = 7;
          final int _cursorIndexOfIsFavorite = 8;
          final int _cursorIndexOfLearningState = 9;
          final int _cursorIndexOfDueAt = 10;
          final List<WordOverview> _result = new ArrayList<WordOverview>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WordOverview _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpCourseId;
            _tmpCourseId = _cursor.getLong(_cursorIndexOfCourseId);
            final String _tmpCourseTitle;
            _tmpCourseTitle = _cursor.getString(_cursorIndexOfCourseTitle);
            final String _tmpTerm;
            _tmpTerm = _cursor.getString(_cursorIndexOfTerm);
            final String _tmpTranslation;
            _tmpTranslation = _cursor.getString(_cursorIndexOfTranslation);
            final String _tmpAlternativeTranslation;
            _tmpAlternativeTranslation = _cursor.getString(_cursorIndexOfAlternativeTranslation);
            final String _tmpIpa;
            _tmpIpa = _cursor.getString(_cursorIndexOfIpa);
            final String _tmpPartOfSpeech;
            _tmpPartOfSpeech = _cursor.getString(_cursorIndexOfPartOfSpeech);
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            final String _tmpLearningState;
            _tmpLearningState = _cursor.getString(_cursorIndexOfLearningState);
            final long _tmpDueAt;
            _tmpDueAt = _cursor.getLong(_cursorIndexOfDueAt);
            _item = new WordOverview(_tmpId,_tmpCourseId,_tmpCourseTitle,_tmpTerm,_tmpTranslation,_tmpAlternativeTranslation,_tmpIpa,_tmpPartOfSpeech,_tmpIsFavorite,_tmpLearningState,_tmpDueAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<VocabItemEntity>> observeDueReviewItems(final long courseId, final long now) {
    final String _sql = "SELECT * FROM vocab_items WHERE courseId = ? AND isDeleted = 0 AND isAccepted = 1 AND learningState != 'NEW' AND dueAt <= ? ORDER BY dueAt ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, courseId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, now);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vocab_items"}, new Callable<List<VocabItemEntity>>() {
      @Override
      @NonNull
      public List<VocabItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCourseId = CursorUtil.getColumnIndexOrThrow(_cursor, "courseId");
          final int _cursorIndexOfTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "term");
          final int _cursorIndexOfNormalizedTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "normalizedTerm");
          final int _cursorIndexOfTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "translation");
          final int _cursorIndexOfAlternativeTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeTranslation");
          final int _cursorIndexOfIpa = CursorUtil.getColumnIndexOrThrow(_cursor, "ipa");
          final int _cursorIndexOfPartOfSpeech = CursorUtil.getColumnIndexOrThrow(_cursor, "partOfSpeech");
          final int _cursorIndexOfGrammarHint = CursorUtil.getColumnIndexOrThrow(_cursor, "grammarHint");
          final int _cursorIndexOfExampleSentence = CursorUtil.getColumnIndexOrThrow(_cursor, "exampleSentence");
          final int _cursorIndexOfSourceLine = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceLine");
          final int _cursorIndexOfParseConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "parseConfidence");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsAccepted = CursorUtil.getColumnIndexOrThrow(_cursor, "isAccepted");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfLearningState = CursorUtil.getColumnIndexOrThrow(_cursor, "learningState");
          final int _cursorIndexOfRememberCount = CursorUtil.getColumnIndexOrThrow(_cursor, "rememberCount");
          final int _cursorIndexOfForgetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "forgetCount");
          final int _cursorIndexOfDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "dueAt");
          final int _cursorIndexOfLastReviewedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReviewedAt");
          final List<VocabItemEntity> _result = new ArrayList<VocabItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VocabItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpCourseId;
            _tmpCourseId = _cursor.getLong(_cursorIndexOfCourseId);
            final String _tmpTerm;
            _tmpTerm = _cursor.getString(_cursorIndexOfTerm);
            final String _tmpNormalizedTerm;
            _tmpNormalizedTerm = _cursor.getString(_cursorIndexOfNormalizedTerm);
            final String _tmpTranslation;
            _tmpTranslation = _cursor.getString(_cursorIndexOfTranslation);
            final String _tmpAlternativeTranslation;
            _tmpAlternativeTranslation = _cursor.getString(_cursorIndexOfAlternativeTranslation);
            final String _tmpIpa;
            _tmpIpa = _cursor.getString(_cursorIndexOfIpa);
            final String _tmpPartOfSpeech;
            _tmpPartOfSpeech = _cursor.getString(_cursorIndexOfPartOfSpeech);
            final String _tmpGrammarHint;
            _tmpGrammarHint = _cursor.getString(_cursorIndexOfGrammarHint);
            final String _tmpExampleSentence;
            _tmpExampleSentence = _cursor.getString(_cursorIndexOfExampleSentence);
            final String _tmpSourceLine;
            _tmpSourceLine = _cursor.getString(_cursorIndexOfSourceLine);
            final double _tmpParseConfidence;
            _tmpParseConfidence = _cursor.getDouble(_cursorIndexOfParseConfidence);
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            final boolean _tmpIsAccepted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsAccepted);
            _tmpIsAccepted = _tmp_1 != 0;
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final String _tmpLearningState;
            _tmpLearningState = _cursor.getString(_cursorIndexOfLearningState);
            final int _tmpRememberCount;
            _tmpRememberCount = _cursor.getInt(_cursorIndexOfRememberCount);
            final int _tmpForgetCount;
            _tmpForgetCount = _cursor.getInt(_cursorIndexOfForgetCount);
            final long _tmpDueAt;
            _tmpDueAt = _cursor.getLong(_cursorIndexOfDueAt);
            final long _tmpLastReviewedAt;
            _tmpLastReviewedAt = _cursor.getLong(_cursorIndexOfLastReviewedAt);
            _item = new VocabItemEntity(_tmpId,_tmpCourseId,_tmpTerm,_tmpNormalizedTerm,_tmpTranslation,_tmpAlternativeTranslation,_tmpIpa,_tmpPartOfSpeech,_tmpGrammarHint,_tmpExampleSentence,_tmpSourceLine,_tmpParseConfidence,_tmpIsFavorite,_tmpIsAccepted,_tmpIsDeleted,_tmpLearningState,_tmpRememberCount,_tmpForgetCount,_tmpDueAt,_tmpLastReviewedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<VocabItemEntity>> observeAllDueReviewItems(final long now) {
    final String _sql = "SELECT * FROM vocab_items WHERE isDeleted = 0 AND isAccepted = 1 AND learningState != 'NEW' AND learningState != 'MASTERED' AND dueAt <= ? ORDER BY dueAt ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, now);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vocab_items"}, new Callable<List<VocabItemEntity>>() {
      @Override
      @NonNull
      public List<VocabItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCourseId = CursorUtil.getColumnIndexOrThrow(_cursor, "courseId");
          final int _cursorIndexOfTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "term");
          final int _cursorIndexOfNormalizedTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "normalizedTerm");
          final int _cursorIndexOfTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "translation");
          final int _cursorIndexOfAlternativeTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeTranslation");
          final int _cursorIndexOfIpa = CursorUtil.getColumnIndexOrThrow(_cursor, "ipa");
          final int _cursorIndexOfPartOfSpeech = CursorUtil.getColumnIndexOrThrow(_cursor, "partOfSpeech");
          final int _cursorIndexOfGrammarHint = CursorUtil.getColumnIndexOrThrow(_cursor, "grammarHint");
          final int _cursorIndexOfExampleSentence = CursorUtil.getColumnIndexOrThrow(_cursor, "exampleSentence");
          final int _cursorIndexOfSourceLine = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceLine");
          final int _cursorIndexOfParseConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "parseConfidence");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsAccepted = CursorUtil.getColumnIndexOrThrow(_cursor, "isAccepted");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfLearningState = CursorUtil.getColumnIndexOrThrow(_cursor, "learningState");
          final int _cursorIndexOfRememberCount = CursorUtil.getColumnIndexOrThrow(_cursor, "rememberCount");
          final int _cursorIndexOfForgetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "forgetCount");
          final int _cursorIndexOfDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "dueAt");
          final int _cursorIndexOfLastReviewedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReviewedAt");
          final List<VocabItemEntity> _result = new ArrayList<VocabItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VocabItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpCourseId;
            _tmpCourseId = _cursor.getLong(_cursorIndexOfCourseId);
            final String _tmpTerm;
            _tmpTerm = _cursor.getString(_cursorIndexOfTerm);
            final String _tmpNormalizedTerm;
            _tmpNormalizedTerm = _cursor.getString(_cursorIndexOfNormalizedTerm);
            final String _tmpTranslation;
            _tmpTranslation = _cursor.getString(_cursorIndexOfTranslation);
            final String _tmpAlternativeTranslation;
            _tmpAlternativeTranslation = _cursor.getString(_cursorIndexOfAlternativeTranslation);
            final String _tmpIpa;
            _tmpIpa = _cursor.getString(_cursorIndexOfIpa);
            final String _tmpPartOfSpeech;
            _tmpPartOfSpeech = _cursor.getString(_cursorIndexOfPartOfSpeech);
            final String _tmpGrammarHint;
            _tmpGrammarHint = _cursor.getString(_cursorIndexOfGrammarHint);
            final String _tmpExampleSentence;
            _tmpExampleSentence = _cursor.getString(_cursorIndexOfExampleSentence);
            final String _tmpSourceLine;
            _tmpSourceLine = _cursor.getString(_cursorIndexOfSourceLine);
            final double _tmpParseConfidence;
            _tmpParseConfidence = _cursor.getDouble(_cursorIndexOfParseConfidence);
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            final boolean _tmpIsAccepted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsAccepted);
            _tmpIsAccepted = _tmp_1 != 0;
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final String _tmpLearningState;
            _tmpLearningState = _cursor.getString(_cursorIndexOfLearningState);
            final int _tmpRememberCount;
            _tmpRememberCount = _cursor.getInt(_cursorIndexOfRememberCount);
            final int _tmpForgetCount;
            _tmpForgetCount = _cursor.getInt(_cursorIndexOfForgetCount);
            final long _tmpDueAt;
            _tmpDueAt = _cursor.getLong(_cursorIndexOfDueAt);
            final long _tmpLastReviewedAt;
            _tmpLastReviewedAt = _cursor.getLong(_cursorIndexOfLastReviewedAt);
            _item = new VocabItemEntity(_tmpId,_tmpCourseId,_tmpTerm,_tmpNormalizedTerm,_tmpTranslation,_tmpAlternativeTranslation,_tmpIpa,_tmpPartOfSpeech,_tmpGrammarHint,_tmpExampleSentence,_tmpSourceLine,_tmpParseConfidence,_tmpIsFavorite,_tmpIsAccepted,_tmpIsDeleted,_tmpLearningState,_tmpRememberCount,_tmpForgetCount,_tmpDueAt,_tmpLastReviewedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Flow<List<VocabItemEntity>> observeNewItems(final long courseId) {
    final String _sql = "SELECT * FROM vocab_items WHERE courseId = ? AND isDeleted = 0 AND isAccepted = 1 AND learningState = 'NEW' ORDER BY parseConfidence DESC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, courseId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vocab_items"}, new Callable<List<VocabItemEntity>>() {
      @Override
      @NonNull
      public List<VocabItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCourseId = CursorUtil.getColumnIndexOrThrow(_cursor, "courseId");
          final int _cursorIndexOfTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "term");
          final int _cursorIndexOfNormalizedTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "normalizedTerm");
          final int _cursorIndexOfTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "translation");
          final int _cursorIndexOfAlternativeTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeTranslation");
          final int _cursorIndexOfIpa = CursorUtil.getColumnIndexOrThrow(_cursor, "ipa");
          final int _cursorIndexOfPartOfSpeech = CursorUtil.getColumnIndexOrThrow(_cursor, "partOfSpeech");
          final int _cursorIndexOfGrammarHint = CursorUtil.getColumnIndexOrThrow(_cursor, "grammarHint");
          final int _cursorIndexOfExampleSentence = CursorUtil.getColumnIndexOrThrow(_cursor, "exampleSentence");
          final int _cursorIndexOfSourceLine = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceLine");
          final int _cursorIndexOfParseConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "parseConfidence");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsAccepted = CursorUtil.getColumnIndexOrThrow(_cursor, "isAccepted");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfLearningState = CursorUtil.getColumnIndexOrThrow(_cursor, "learningState");
          final int _cursorIndexOfRememberCount = CursorUtil.getColumnIndexOrThrow(_cursor, "rememberCount");
          final int _cursorIndexOfForgetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "forgetCount");
          final int _cursorIndexOfDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "dueAt");
          final int _cursorIndexOfLastReviewedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReviewedAt");
          final List<VocabItemEntity> _result = new ArrayList<VocabItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VocabItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpCourseId;
            _tmpCourseId = _cursor.getLong(_cursorIndexOfCourseId);
            final String _tmpTerm;
            _tmpTerm = _cursor.getString(_cursorIndexOfTerm);
            final String _tmpNormalizedTerm;
            _tmpNormalizedTerm = _cursor.getString(_cursorIndexOfNormalizedTerm);
            final String _tmpTranslation;
            _tmpTranslation = _cursor.getString(_cursorIndexOfTranslation);
            final String _tmpAlternativeTranslation;
            _tmpAlternativeTranslation = _cursor.getString(_cursorIndexOfAlternativeTranslation);
            final String _tmpIpa;
            _tmpIpa = _cursor.getString(_cursorIndexOfIpa);
            final String _tmpPartOfSpeech;
            _tmpPartOfSpeech = _cursor.getString(_cursorIndexOfPartOfSpeech);
            final String _tmpGrammarHint;
            _tmpGrammarHint = _cursor.getString(_cursorIndexOfGrammarHint);
            final String _tmpExampleSentence;
            _tmpExampleSentence = _cursor.getString(_cursorIndexOfExampleSentence);
            final String _tmpSourceLine;
            _tmpSourceLine = _cursor.getString(_cursorIndexOfSourceLine);
            final double _tmpParseConfidence;
            _tmpParseConfidence = _cursor.getDouble(_cursorIndexOfParseConfidence);
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            final boolean _tmpIsAccepted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsAccepted);
            _tmpIsAccepted = _tmp_1 != 0;
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final String _tmpLearningState;
            _tmpLearningState = _cursor.getString(_cursorIndexOfLearningState);
            final int _tmpRememberCount;
            _tmpRememberCount = _cursor.getInt(_cursorIndexOfRememberCount);
            final int _tmpForgetCount;
            _tmpForgetCount = _cursor.getInt(_cursorIndexOfForgetCount);
            final long _tmpDueAt;
            _tmpDueAt = _cursor.getLong(_cursorIndexOfDueAt);
            final long _tmpLastReviewedAt;
            _tmpLastReviewedAt = _cursor.getLong(_cursorIndexOfLastReviewedAt);
            _item = new VocabItemEntity(_tmpId,_tmpCourseId,_tmpTerm,_tmpNormalizedTerm,_tmpTranslation,_tmpAlternativeTranslation,_tmpIpa,_tmpPartOfSpeech,_tmpGrammarHint,_tmpExampleSentence,_tmpSourceLine,_tmpParseConfidence,_tmpIsFavorite,_tmpIsAccepted,_tmpIsDeleted,_tmpLearningState,_tmpRememberCount,_tmpForgetCount,_tmpDueAt,_tmpLastReviewedAt);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getItem(final long itemId,
      final Continuation<? super VocabItemEntity> $completion) {
    final String _sql = "SELECT * FROM vocab_items WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, itemId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<VocabItemEntity>() {
      @Override
      @Nullable
      public VocabItemEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCourseId = CursorUtil.getColumnIndexOrThrow(_cursor, "courseId");
          final int _cursorIndexOfTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "term");
          final int _cursorIndexOfNormalizedTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "normalizedTerm");
          final int _cursorIndexOfTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "translation");
          final int _cursorIndexOfAlternativeTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeTranslation");
          final int _cursorIndexOfIpa = CursorUtil.getColumnIndexOrThrow(_cursor, "ipa");
          final int _cursorIndexOfPartOfSpeech = CursorUtil.getColumnIndexOrThrow(_cursor, "partOfSpeech");
          final int _cursorIndexOfGrammarHint = CursorUtil.getColumnIndexOrThrow(_cursor, "grammarHint");
          final int _cursorIndexOfExampleSentence = CursorUtil.getColumnIndexOrThrow(_cursor, "exampleSentence");
          final int _cursorIndexOfSourceLine = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceLine");
          final int _cursorIndexOfParseConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "parseConfidence");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsAccepted = CursorUtil.getColumnIndexOrThrow(_cursor, "isAccepted");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfLearningState = CursorUtil.getColumnIndexOrThrow(_cursor, "learningState");
          final int _cursorIndexOfRememberCount = CursorUtil.getColumnIndexOrThrow(_cursor, "rememberCount");
          final int _cursorIndexOfForgetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "forgetCount");
          final int _cursorIndexOfDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "dueAt");
          final int _cursorIndexOfLastReviewedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReviewedAt");
          final VocabItemEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpCourseId;
            _tmpCourseId = _cursor.getLong(_cursorIndexOfCourseId);
            final String _tmpTerm;
            _tmpTerm = _cursor.getString(_cursorIndexOfTerm);
            final String _tmpNormalizedTerm;
            _tmpNormalizedTerm = _cursor.getString(_cursorIndexOfNormalizedTerm);
            final String _tmpTranslation;
            _tmpTranslation = _cursor.getString(_cursorIndexOfTranslation);
            final String _tmpAlternativeTranslation;
            _tmpAlternativeTranslation = _cursor.getString(_cursorIndexOfAlternativeTranslation);
            final String _tmpIpa;
            _tmpIpa = _cursor.getString(_cursorIndexOfIpa);
            final String _tmpPartOfSpeech;
            _tmpPartOfSpeech = _cursor.getString(_cursorIndexOfPartOfSpeech);
            final String _tmpGrammarHint;
            _tmpGrammarHint = _cursor.getString(_cursorIndexOfGrammarHint);
            final String _tmpExampleSentence;
            _tmpExampleSentence = _cursor.getString(_cursorIndexOfExampleSentence);
            final String _tmpSourceLine;
            _tmpSourceLine = _cursor.getString(_cursorIndexOfSourceLine);
            final double _tmpParseConfidence;
            _tmpParseConfidence = _cursor.getDouble(_cursorIndexOfParseConfidence);
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            final boolean _tmpIsAccepted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsAccepted);
            _tmpIsAccepted = _tmp_1 != 0;
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final String _tmpLearningState;
            _tmpLearningState = _cursor.getString(_cursorIndexOfLearningState);
            final int _tmpRememberCount;
            _tmpRememberCount = _cursor.getInt(_cursorIndexOfRememberCount);
            final int _tmpForgetCount;
            _tmpForgetCount = _cursor.getInt(_cursorIndexOfForgetCount);
            final long _tmpDueAt;
            _tmpDueAt = _cursor.getLong(_cursorIndexOfDueAt);
            final long _tmpLastReviewedAt;
            _tmpLastReviewedAt = _cursor.getLong(_cursorIndexOfLastReviewedAt);
            _result = new VocabItemEntity(_tmpId,_tmpCourseId,_tmpTerm,_tmpNormalizedTerm,_tmpTranslation,_tmpAlternativeTranslation,_tmpIpa,_tmpPartOfSpeech,_tmpGrammarHint,_tmpExampleSentence,_tmpSourceLine,_tmpParseConfidence,_tmpIsFavorite,_tmpIsAccepted,_tmpIsDeleted,_tmpLearningState,_tmpRememberCount,_tmpForgetCount,_tmpDueAt,_tmpLastReviewedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<VocabItemEntity> observeItem(final long itemId) {
    final String _sql = "SELECT * FROM vocab_items WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, itemId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"vocab_items"}, new Callable<VocabItemEntity>() {
      @Override
      @Nullable
      public VocabItemEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCourseId = CursorUtil.getColumnIndexOrThrow(_cursor, "courseId");
          final int _cursorIndexOfTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "term");
          final int _cursorIndexOfNormalizedTerm = CursorUtil.getColumnIndexOrThrow(_cursor, "normalizedTerm");
          final int _cursorIndexOfTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "translation");
          final int _cursorIndexOfAlternativeTranslation = CursorUtil.getColumnIndexOrThrow(_cursor, "alternativeTranslation");
          final int _cursorIndexOfIpa = CursorUtil.getColumnIndexOrThrow(_cursor, "ipa");
          final int _cursorIndexOfPartOfSpeech = CursorUtil.getColumnIndexOrThrow(_cursor, "partOfSpeech");
          final int _cursorIndexOfGrammarHint = CursorUtil.getColumnIndexOrThrow(_cursor, "grammarHint");
          final int _cursorIndexOfExampleSentence = CursorUtil.getColumnIndexOrThrow(_cursor, "exampleSentence");
          final int _cursorIndexOfSourceLine = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceLine");
          final int _cursorIndexOfParseConfidence = CursorUtil.getColumnIndexOrThrow(_cursor, "parseConfidence");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final int _cursorIndexOfIsAccepted = CursorUtil.getColumnIndexOrThrow(_cursor, "isAccepted");
          final int _cursorIndexOfIsDeleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isDeleted");
          final int _cursorIndexOfLearningState = CursorUtil.getColumnIndexOrThrow(_cursor, "learningState");
          final int _cursorIndexOfRememberCount = CursorUtil.getColumnIndexOrThrow(_cursor, "rememberCount");
          final int _cursorIndexOfForgetCount = CursorUtil.getColumnIndexOrThrow(_cursor, "forgetCount");
          final int _cursorIndexOfDueAt = CursorUtil.getColumnIndexOrThrow(_cursor, "dueAt");
          final int _cursorIndexOfLastReviewedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastReviewedAt");
          final VocabItemEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpCourseId;
            _tmpCourseId = _cursor.getLong(_cursorIndexOfCourseId);
            final String _tmpTerm;
            _tmpTerm = _cursor.getString(_cursorIndexOfTerm);
            final String _tmpNormalizedTerm;
            _tmpNormalizedTerm = _cursor.getString(_cursorIndexOfNormalizedTerm);
            final String _tmpTranslation;
            _tmpTranslation = _cursor.getString(_cursorIndexOfTranslation);
            final String _tmpAlternativeTranslation;
            _tmpAlternativeTranslation = _cursor.getString(_cursorIndexOfAlternativeTranslation);
            final String _tmpIpa;
            _tmpIpa = _cursor.getString(_cursorIndexOfIpa);
            final String _tmpPartOfSpeech;
            _tmpPartOfSpeech = _cursor.getString(_cursorIndexOfPartOfSpeech);
            final String _tmpGrammarHint;
            _tmpGrammarHint = _cursor.getString(_cursorIndexOfGrammarHint);
            final String _tmpExampleSentence;
            _tmpExampleSentence = _cursor.getString(_cursorIndexOfExampleSentence);
            final String _tmpSourceLine;
            _tmpSourceLine = _cursor.getString(_cursorIndexOfSourceLine);
            final double _tmpParseConfidence;
            _tmpParseConfidence = _cursor.getDouble(_cursorIndexOfParseConfidence);
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            final boolean _tmpIsAccepted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsAccepted);
            _tmpIsAccepted = _tmp_1 != 0;
            final boolean _tmpIsDeleted;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsDeleted);
            _tmpIsDeleted = _tmp_2 != 0;
            final String _tmpLearningState;
            _tmpLearningState = _cursor.getString(_cursorIndexOfLearningState);
            final int _tmpRememberCount;
            _tmpRememberCount = _cursor.getInt(_cursorIndexOfRememberCount);
            final int _tmpForgetCount;
            _tmpForgetCount = _cursor.getInt(_cursorIndexOfForgetCount);
            final long _tmpDueAt;
            _tmpDueAt = _cursor.getLong(_cursorIndexOfDueAt);
            final long _tmpLastReviewedAt;
            _tmpLastReviewedAt = _cursor.getLong(_cursorIndexOfLastReviewedAt);
            _result = new VocabItemEntity(_tmpId,_tmpCourseId,_tmpTerm,_tmpNormalizedTerm,_tmpTranslation,_tmpAlternativeTranslation,_tmpIpa,_tmpPartOfSpeech,_tmpGrammarHint,_tmpExampleSentence,_tmpSourceLine,_tmpParseConfidence,_tmpIsFavorite,_tmpIsAccepted,_tmpIsDeleted,_tmpLearningState,_tmpRememberCount,_tmpForgetCount,_tmpDueAt,_tmpLastReviewedAt);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object countPending(final long courseId, final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM vocab_items WHERE courseId = ? AND isAccepted = 0 AND isDeleted = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, courseId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
