package com.example.aliaslight.ui.main;

import android.app.Application;
import android.util.Log;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.aliaslight.GeminiCallback;
import com.example.aliaslight.GeminiManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AliasViewModel extends AndroidViewModel {
    // TODO: Implement the ViewModel
//    AliasModel model;
    GeminiManager gm;


    private MutableLiveData<Boolean> onProcess = new MutableLiveData<>();

    private MutableLiveData<String>
            alias = new MutableLiveData<>()
            , nextHint = new MutableLiveData<>();

//    private MutableLiveData<List<String>>
//            hints = new MutableLiveData<>();

    private MutableLiveData<Boolean> success = new MutableLiveData<>();

    private ArrayList<String> hintsFull = new ArrayList<>();
    private int i = 0;


    public AliasViewModel(Application app) {
        super(app);
//        model = new AliasModel(app);
        onProcess.setValue(true);
        gm = GeminiManager.getInstance(app);
        gm.startChat();
//        hints.setValue(new ArrayList<>());

        // start the game!
        newAlias();
    }

    public void nextHint() {

        if (alias.getValue() == null || alias.getValue().isBlank()) {
            // something went wrong, do it again
            newAlias();
            return;
        }
        Log.d("HINTS_FULL", Arrays.toString(hintsFull.toArray()));

        if (!onProcess.getValue() && i < hintsFull.size()) { // note - if there are hints on the way - this will not execute
            String nextHint = hintsFull.get(i++);
            this.nextHint.setValue(nextHint);
//            Log.d("HINTS", "Before update: " + hints.getValue());
//            hints.getValue().add(nextHint);
//            Log.d("HINTS", "After update: " + hints.getValue());
//            List<String> newList = new ArrayList<>(hints.getValue());
//            hints.postValue(newList);


            if (i == hintsFull.size()-1) { // about to finish all hints!
                moreHints();
            }
        }
    }

    private void moreHints() {
        onProcess.setValue(true);
        gm.sendChatMessage("תן לי עוד הסברים לאותה מילה.", new GeminiCallback() {
            @Override
            public void onSuccess(String result) {
                String[] lines = result.split(DELIMITER);
                addHints(lines);
                onProcess.postValue(false);
            }

            @Override
            public void onError(Throwable error) {
                Log.e("MORE FAILED", error.toString());
            }
        });
    }

    public void check(String alias) {
        if (alias.equals(this.alias.getValue())) { // SUCCESS
//            model.nextAlias(); TODO
            success.setValue(true);
            newAlias();
        } else {
            success.setValue(false);
        }
    }

    private void newAlias() {
        success.setValue(null);
        onProcess.setValue(true);
        gm.sendChatMessage("הבא בתור", new GeminiCallback() {
            @Override
            public void onSuccess(String result) {
                Log.d("ALIAS AND HINTS", result);
                String[] lines = result.split(DELIMITER);
                Log.d("LINES[0]", lines[0]);
                alias.postValue(lines[0].trim());
                String[] hintsArray = Arrays.copyOfRange(lines, 1, lines.length);
                Log.d("NEW_HINTS_ARRAY", Arrays.toString(hintsArray));
                setNewHints(hintsArray);
                onProcess.postValue(false);
                nextHint();
            }

            @Override
            public void onError(Throwable error) {
                Log.e("NEXT FAILED", error.toString());
            }
        });
    }

    private void setNewHints(String[] newHints) {
        Log.d("LINES", Arrays.toString(newHints));
        hintsFull.clear();
        i = 0;
//        hints.postValue(new ArrayList<>()); // init the exported hints
        addHints(newHints);
    }

    private void addHints(String[] hints) {
        List<String> list = Arrays.asList(hints);
        Log.d("HINTS LIST", list.toString());
        hintsFull.addAll(list);
    }

    public LiveData<String> getAlias() {
        return alias;
    }

//    public LiveData<List<String>> getHints() {
//        return hints;
//    }

    public LiveData<Boolean> getSuccess() {
        return success;
    }

    public LiveData<Boolean> getOnProcess() {
        return onProcess;
    }

    public MutableLiveData<String> getNextHint() {
        return nextHint;
    }

    private static final String NL_REGEX = "\n";

    private static final String DELIMITER = "#";
}



