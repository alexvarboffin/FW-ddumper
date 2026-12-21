package com.walhalla.fwdumper.ui.fragment.tab;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.databinding.DataBindingUtil;
import com.walhalla.domain.interactors.AdvertInteractor;
import com.walhalla.domain.interactors.impl.AdvertInteractorImpl;


import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.SubMenu;
import android.view.View;
import android.view.ViewGroup;


import com.walhalla.boilerplate.domain.executor.impl.BackgroundExecutor;
import com.walhalla.boilerplate.threading.MainThreadImpl;
import com.walhalla.data.Data;
import com.walhalla.domen.ShellCommand;
import eu.chainfire.libsuperuser.Shell;
import com.walhalla.domen.item.Obj;
import android.widget.Toast;

import com.walhalla.fwdumper.Application;
import com.walhalla.fwdumper.ByNamePath;
import com.walhalla.fwdumper.DumperManager;
import com.walhalla.fwdumper.MainActivity;
import com.walhalla.fwdumper.R;
import com.walhalla.fwdumper.databinding.FragmentBlocksListBinding;
import com.walhalla.presentation.view.BlockListView;
import com.walhalla.fwdumper.ui.fragment.BaseFragment;
import com.walhalla.fwdumper.ui.fragment.RecyclerFragment;

import java.util.ArrayList;
import java.util.List;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

/**
 * Created by combo on 12/29/2017.
 */

public class BlockListFragment
        extends BaseFragment implements BlockListView
{


    private static final String TAG = "@@@";
    private static final String LS_PREFIX = "ls -la ";
    private DumperManager mDumperManager;
    private FragmentBlocksListBinding mBinding;
    private final ArrayList<String> navigation = new ArrayList<>();
    private boolean hideNoise = true;
    private boolean currentSlotOnly;
    private String slotSuffix = "";
    private String nameQuery = "";


    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mDumperManager = DumperManager.getInstance();
        setHasOptionsMenu(true);
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        inflater.inflate(R.menu.blocklist, menu);

        SubMenu subMenu = menu.getItem(0).getSubMenu();

        int i = 0;
        for (ShellCommand command : mDumperManager.getCommands()) {
            subMenu.add(Menu.NONE, i, Menu.NONE, command.getCommand());
            subMenu.getItem(i).setIcon(ContextCompat.getDrawable(getContext(), R.mipmap.ic_launcher));
            i++;
        }

        super.onCreateOptionsMenu(menu, inflater);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (mDumperManager.getCommands().size() > id) {
            exec(id);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void exec(int id) {
        ShellCommand fwCommand = mDumperManager.getCommands().get(id);
        if (id == 1) {
            openByName();
            return;
        }
        if (getActivity() != null) {
            ((MainActivity) getActivity()).executeTheCommand(fwCommand, false);
        }
    }

    private void openByName() {
        new Thread(() -> {
            String path = ByNamePath.resolve();
            if (!isAdded() || getActivity() == null) {
                return;
            }
            getActivity().runOnUiThread(() -> {
                if (path == null) {
                    Toast.makeText(getContext(), R.string.by_name_missing, Toast.LENGTH_SHORT).show();
                    return;
                }
                ((MainActivity) getActivity()).executeTheCommand(new Data.LaCommand(path), false);
            });
        }).start();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        mBinding = DataBindingUtil.inflate(inflater, R.layout.fragment_blocks_list, container, false);
        return mBinding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


//        getChildFragmentManager().beginTransaction()
//                .add(R.id.fl_container, null, "@tag");

        mBinding.btnPathBack.setOnClickListener(v -> navigateBack());
        mBinding.btnByName.setOnClickListener(v -> openByName());
        mBinding.switchHideNoise.setChecked(hideNoise);
        mBinding.switchHideNoise.setOnCheckedChangeListener((button, checked) -> {
            hideNoise = checked;
            applyHideNoise();
        });
        mBinding.switchCurrentSlot.setOnCheckedChangeListener((button, checked) -> {
            currentSlotOnly = checked;
            applyHideNoise();
        });
        mBinding.blockSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                nameQuery = s == null ? "" : s.toString();
                applyHideNoise();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
        getChildFragmentManager().addOnBackStackChangedListener(this::applyHideNoise);
        bindPathBar();
        loadDeviceProps();

        exec(0);




        Application application = (Application) getActivity().getApplication();

        //Handler handler = new Handler();
        AdvertInteractorImpl interactor = new AdvertInteractorImpl(application.getmAdvertRepository());
        interactor.selectView(mBinding.bottomContainer02, new AdvertInteractor.Callback<View>() {
            @Override
            public void onMessageRetrieved(int id, View message) {
                try {
                    //viewGroup.removeView(message);
                    if (message.getParent() != null) {
                        ((ViewGroup) message.getParent()).removeView(message);
                    }
                    mBinding.bottomContainer02.addView(message);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onRetrievalFailed(String error) {
                Log.i(TAG, "onRetrievalFailed: ");
            }
        });


//        AdView mAdView = AdMobCase.createBanner(getContext(), "ca-app-pub-5111357348858303/2564038379");
//        mAdView.setAdListener(new AdListener(mAdView));
//        mAdView.loadAd(AdMobCase.buildAdRequest());
//        mBinding.bottomContainer02.addView(mAdView);
    }


    //=================================
    //From presenter
    //================================

    @Override
    public void showError(String err) {
//        APIError err = new APIError();
//        err.setErrorMsg(errorMsg);
//        adapter.swap(err);
//        Toast.makeText(getContext(), errorMsg, Toast.LENGTH_SHORT).show();
    }

//    @Override
//    public void showError(int err) {
//        showError(getString(err));
//    }

    @Override
    public void showData(ArrayList<Obj> data) {
        showListing(data, null, true);
    }

    public void showListing(ArrayList<Obj> data, String command, boolean push) {
        if (mBinding == null) {
            return;
        }
        if (!push) {
            if (!getChildFragmentManager().isStateSaved()) {
                getChildFragmentManager().popBackStackImmediate(
                        null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
            }
            navigation.clear();
        }
        data = deniedListing(data);
        navigation.add(pathLabel(command));
        bindPathBar();
        getChildFragmentManager().beginTransaction()
                .addToBackStack(null)
                .replace(mBinding.mainContainer.getId(),
                        RecyclerFragment.newInstance(data, hideNoise, currentSlotOnly, slotSuffix, nameQuery), "@tag")
                .commitAllowingStateLoss();
    }

    public boolean navigateBack() {
        if (navigation.size() <= 1) {
            return false;
        }
        navigation.remove(navigation.size() - 1);
        getChildFragmentManager().popBackStack();
        bindPathBar();
        return true;
    }

    private ArrayList<Obj> deniedListing(ArrayList<Obj> data) {
        if (mBinding == null) {
            return data;
        }
        boolean denied = false;
        if (data != null) {
            for (Obj obj : data) {
                String text = obj == null ? "" : String.valueOf(obj);
                if (text.contains("Permission denied") || text.contains("Permission denial")) {
                    denied = true;
                    break;
                }
            }
        }
        mBinding.tvListStatus.setVisibility(denied ? View.VISIBLE : View.GONE);
        if (denied) {
            mBinding.tvListStatus.setText(R.string.block_list_denied);
            ArrayList<Obj> message = new ArrayList<>();
            message.add(new Obj(getString(R.string.block_list_denied)));
            return message;
        }
        return data;
    }

    private void applyHideNoise() {
        if (mBinding == null) {
            return;
        }
        Fragment current = getChildFragmentManager().findFragmentById(mBinding.mainContainer.getId());
        if (current instanceof RecyclerFragment) {
            RecyclerFragment list = (RecyclerFragment) current;
            list.setHideNoise(hideNoise);
            list.setSlotFilter(currentSlotOnly, slotSuffix);
            list.setQuery(nameQuery);
        }
    }

    private void bindPathBar() {
        if (mBinding == null) {
            return;
        }
        String path = navigation.isEmpty() ? "" : navigation.get(navigation.size() - 1);
        mBinding.tvCurrentPath.setText(path);
        boolean canBack = navigation.size() > 1;
        mBinding.btnPathBack.setEnabled(canBack);
        mBinding.btnPathBack.setAlpha(canBack ? 1f : 0.3f);
    }

    private void loadDeviceProps() {
        new Thread(() -> {
            List<String> lines = Shell.SH.run(
                    "getprop ro.product.model; getprop ro.product.device; "
                            + "getprop ro.build.fingerprint; getprop ro.boot.slot_suffix; "
                            + "getprop ro.boot.verifiedbootstate; getprop ro.boot.vbmeta.device_state");
            if (!isAdded() || lines == null || lines.size() < 6) {
                return;
            }
            String title = textOrDash(lines.get(0)) + " · " + textOrDash(lines.get(1));
            String slot = textOrDash(lines.get(3));
            slotSuffix = "—".equals(slot) ? "" : slot;
            String verified = textOrDash(lines.get(4));
            String lock = textOrDash(lines.get(5));
            String boot = "slot " + slot + " · verified " + verified + " · " + lock;
            String fingerprint = lines.get(2) == null ? "" : lines.get(2).trim();
            int bootColor = verifiedColor(verified);
            if (getActivity() == null) {
                return;
            }
            getActivity().runOnUiThread(() -> {
                if (mBinding == null) {
                    return;
                }
                mBinding.tvDeviceTitle.setText(title);
                mBinding.tvDeviceBoot.setText(boot);
                mBinding.tvDeviceBoot.setTextColor(bootColor);
                mBinding.tvDeviceFingerprint.setText(fingerprint);
                applyHideNoise();
            });
        }).start();
    }

    private static String textOrDash(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "—";
        }
        return value.trim();
    }

    private static int verifiedColor(String verified) {
        if ("green".equals(verified)) {
            return 0xFF1B7A3A;
        }
        if ("yellow".equals(verified) || "orange".equals(verified)) {
            return 0xFFE65100;
        }
        if ("red".equals(verified)) {
            return 0xFFB71C1C;
        }
        return 0xFF004D60;
    }

    private static String pathLabel(String command) {
        if (command == null) {
            return "";
        }
        if (command.startsWith(LS_PREFIX)) {
            return command.substring(LS_PREFIX.length()).trim();
        }
        return command;
    }

}
