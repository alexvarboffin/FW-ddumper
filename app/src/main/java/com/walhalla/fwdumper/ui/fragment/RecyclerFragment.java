package com.walhalla.fwdumper.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.walhalla.domen.item.MyObj;
import com.walhalla.domen.item.Obj;
import com.walhalla.fwdumper.R;
import com.walhalla.fwdumper.ui.adapter.ComplexAdapter;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class RecyclerFragment extends Fragment {

    private static final String KEY_DATA_LIST = "key:arr:list:ccc";
    private static final String KEY_HIDE_NOISE = "key:hide:noise";
    private static final String KEY_SLOT_ONLY = "key:slot:only";
    private static final String KEY_SLOT = "key:slot";
    private static final String KEY_QUERY = "key:query";
    private static final Pattern NOISE_NAME = Pattern.compile("^(?:loop|ram|zram)\\d+$");
    private static final Pattern SLOT_NAME = Pattern.compile(".*_[ab]$");
    private ArrayList<Obj> mArrayList;
    private boolean mHideNoise = true;
    private boolean mSlotOnly;
    private String mSlot = "";
    private String mQuery = "";

    private ComplexAdapter mAdapter;
    private RecyclerView mRecyclerView;
    //private SwipeRefreshLayout swipeRefreshLayout;


    @SuppressWarnings("unchecked")
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (mAdapter == null) {
            mAdapter = new ComplexAdapter(getContext());
        }
        mAdapter.setChildItemClickListener((ComplexAdapter.ChildItemClickListener) getActivity());

        if (getArguments() != null) {
            mHideNoise = getArguments().getBoolean(KEY_HIDE_NOISE, true);
            mSlotOnly = getArguments().getBoolean(KEY_SLOT_ONLY, false);
            mSlot = getArguments().getString(KEY_SLOT, "");
            mQuery = getArguments().getString(KEY_QUERY, "");
            mArrayList = (ArrayList<Obj>) getArguments().getSerializable(KEY_DATA_LIST);
            showData(mArrayList);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_recycler, container, false);
//        TextView textView = view.findViewById(R.id.textView);
//        String zz = new String(new char[555]).replace("\0", "#");
//        textView.setText(zz);
        init(view);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mRecyclerView.setHasFixedSize(true);
        LinearLayoutManager manager = new LinearLayoutManager(getContext());
        manager.setOrientation(RecyclerView.VERTICAL);
        mRecyclerView.setLayoutManager(manager);
        mRecyclerView.addItemDecoration(new DividerItemDecoration(getContext(), LinearLayoutManager.VERTICAL));
//        swipeRefreshLayout.setOnRefreshListener(initInstances());
        mRecyclerView.setAdapter(mAdapter);
    }

    private void initInstances() {
        //...
        //swipeRefreshLayout.setRefreshing(false);
    }

    private void init(View view) {
        //swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_layout);
        mRecyclerView = view.findViewById(R.id.recyclerView);
    }

    public static RecyclerFragment newInstance(ArrayList<Obj> data, boolean hideNoise) {
        return newInstance(data, hideNoise, false, "", "");
    }

    public static RecyclerFragment newInstance(ArrayList<Obj> data, boolean hideNoise,
                                               boolean slotOnly, String slot, String query) {
        RecyclerFragment fragment = new RecyclerFragment();
        Bundle args = new Bundle();
        args.putSerializable(KEY_DATA_LIST, data);
        args.putBoolean(KEY_HIDE_NOISE, hideNoise);
        args.putBoolean(KEY_SLOT_ONLY, slotOnly);
        args.putString(KEY_SLOT, slot == null ? "" : slot);
        args.putString(KEY_QUERY, query == null ? "" : query);
        fragment.setArguments(args);
        return fragment;
    }


    //=================================
    //From presenter
    //================================

    //    @Override
//    public void showError(String err) {
////        APIError err = new APIError();
////        err.setErrorMsg(errorMsg);
////        mAdapter.swap(err);
////        Toast.makeText(getContext(), errorMsg, Toast.LENGTH_SHORT).show();
//    }
//
////    @Override
////    public void showError(int err) {
////        showError(getString(err));
////    }
//
//    @Override
    public void showData(ArrayList<Obj> data) {
        mArrayList = data;
        mAdapter.swap(visibleItems());
    }

    public void setHideNoise(boolean hideNoise) {
        mHideNoise = hideNoise;
        refreshVisible();
    }

    public void setSlotFilter(boolean slotOnly, String slot) {
        mSlotOnly = slotOnly;
        mSlot = slot == null ? "" : slot;
        refreshVisible();
    }

    public void setQuery(String query) {
        mQuery = query == null ? "" : query;
        refreshVisible();
    }

    private void refreshVisible() {
        if (mAdapter != null && mArrayList != null) {
            mAdapter.swap(visibleItems());
        }
    }

    private List<Obj> visibleItems() {
        if (mArrayList == null) {
            return mArrayList;
        }
        ArrayList<Obj> visible = new ArrayList<>();
        String query = mQuery.trim().toLowerCase();
        for (Obj obj : mArrayList) {
            if (mHideNoise && isNoise(obj)) {
                continue;
            }
            if (mSlotOnly && otherSlot(obj)) {
                continue;
            }
            if (!query.isEmpty()) {
                String name = obj.getName() == null ? "" : obj.getName().toLowerCase();
                if (!name.contains(query)) {
                    continue;
                }
            }
            visible.add(obj);
        }
        return visible;
    }

    private boolean otherSlot(Obj obj) {
        if (mSlot == null || mSlot.isEmpty() || obj instanceof MyObj && ((MyObj) obj).isDirectory()) {
            return false;
        }
        String name = obj.getName();
        if (name == null || !SLOT_NAME.matcher(name).matches()) {
            return false;
        }
        return !name.endsWith(mSlot);
    }

    private static boolean isNoise(Obj obj) {
        if (obj instanceof MyObj && ((MyObj) obj).isDirectory()) {
            return false;
        }
        String name = obj.getName();
        return name != null && NOISE_NAME.matcher(name).matches();
    }
}
