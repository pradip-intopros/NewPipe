package org.schabi.newpipe.settings;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.fragment.app.DialogFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.schabi.newpipe.R;
import org.schabi.newpipe.error.ErrorInfo;
import org.schabi.newpipe.error.ErrorUtil;
import org.schabi.newpipe.error.UserAction;
import org.schabi.newpipe.extractor.NewPipe;
import org.schabi.newpipe.extractor.ServiceList;
import org.schabi.newpipe.extractor.StreamingService;
import org.schabi.newpipe.util.KioskTranslator;
import org.schabi.newpipe.util.ServiceHelper;
import org.schabi.newpipe.util.ThemeHelper;

import java.util.List;
import java.util.Vector;

/**
 * Created by Christian Schabesberger on 09.10.17.
 * SelectKioskFragment.java is part of NewPipe.
 * <p>
 * NewPipe is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * </p>
 * <p>
 * NewPipe is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * </p>
 * <p>
 * You should have received a copy of the GNU General Public License
 * along with NewPipe. If not, see <http://www.gnu.org/licenses/>.
 * </p>
 */

public class SelectKioskFragment extends DialogFragment {
    private SelectKioskAdapter selectKioskAdapter = null;
    private OnSelectedListener onSelectedListener = null;

    private View emptyStateView;
    private RecyclerView itemsList;

    public static SelectKioskFragment getInstance(final OnSelectedListener listener) {
        final SelectKioskFragment instance = new SelectKioskFragment();
        instance.onSelectedListener = listener;
        return instance;
    }

    public void setOnSelectedListener(final OnSelectedListener listener) {
        this.onSelectedListener = listener;
    }

    @Override
    public void onCreate(@Nullable final Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(STYLE_NO_TITLE, ThemeHelper.getDialogTheme(getContext()));
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull final LayoutInflater inflater,
                             @Nullable final ViewGroup container,
                             @Nullable final Bundle savedInstanceState) {
        return inflater.inflate(R.layout.select_kiosk_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull final View view, @Nullable final Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        emptyStateView = view.findViewById(R.id.empty_state_view);
        itemsList = view.findViewById(R.id.items_list);
        itemsList.setLayoutManager(new LinearLayoutManager(getContext()));

        try {
            selectKioskAdapter = new SelectKioskAdapter();
            itemsList.setAdapter(selectKioskAdapter);
        } catch (final Exception e) {
            ErrorUtil.showSnackbar(this, new ErrorInfo(e, UserAction.REQUESTED_KIOSK, "kiosks"));
        }

        updateEmptyState();
    }

    private void updateEmptyState() {
        if (selectKioskAdapter != null && selectKioskAdapter.getItemCount() > 0) {
            emptyStateView.setVisibility(View.GONE);
            itemsList.setVisibility(View.VISIBLE);
        } else {
            emptyStateView.setVisibility(View.VISIBLE);
            itemsList.setVisibility(View.GONE);
        }
    }

    private void onItemSelected(final Entry entry) {
        if (onSelectedListener != null) {
            onSelectedListener.onKioskSelected(entry.serviceId, entry.kioskId, entry.kioskName);
        }
        dismiss();
    }

    /*//////////////////////////////////////////////////////////////////////////
    // Interfaces
    //////////////////////////////////////////////////////////////////////////*/

    public interface OnSelectedListener {
        void onKioskSelected(int serviceId, String kioskId, String kioskName);
    }

    private class SelectKioskAdapter
            extends RecyclerView.Adapter<SelectKioskAdapter.SelectKioskItemHolder> {
        private final List<Entry> kioskList = new Vector<>();

        SelectKioskAdapter() throws Exception {
            for (final StreamingService service : NewPipe.getServices()) {
                if (service.getServiceId() != ServiceList.YouTube.getServiceId()) {
                    continue;
                }
                for (final String kioskId : service.getKioskList().getAvailableKiosks()) {
                    final String name = String.format(getString(R.string.service_kiosk_string),
                            service.getServiceInfo().getName(),
                            KioskTranslator.getTranslatedKioskName(kioskId, getContext()));
                    kioskList.add(new Entry(ServiceHelper.getIcon(service.getServiceId()),
                            service.getServiceId(), kioskId, name));
                }
            }
        }

        @Override
        @NonNull
        public SelectKioskItemHolder onCreateViewHolder(@NonNull final ViewGroup parent,
                                                         final int viewType) {
            return new SelectKioskItemHolder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.select_kiosk_item, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull final SelectKioskItemHolder holder,
                                     final int position) {
            final Entry entry = kioskList.get(position);
            holder.itemIconView.setImageDrawable(AppCompatResources.getDrawable(
                    getContext(), entry.serviceIconRes));
            holder.itemNameView.setText(entry.kioskName);
            holder.itemView.setOnClickListener(v -> onItemSelected(entry));
        }

        @Override
        public int getItemCount() {
            return kioskList.size();
        }

        class SelectKioskItemHolder extends RecyclerView.ViewHolder {
            private final ImageView itemIconView;
            private final TextView itemNameView;

            SelectKioskItemHolder(final View v) {
                super(v);
                itemIconView = v.findViewById(R.id.item_icon_view);
                itemNameView = v.findViewById(R.id.item_name_view);
            }
        }
    }

    private static class Entry {
        final int serviceIconRes;
        final int serviceId;
        final String kioskId;
        final String kioskName;

        Entry(final int serviceIconRes, final int serviceId,
              final String kioskId, final String kioskName) {
            this.serviceIconRes = serviceIconRes;
            this.serviceId = serviceId;
            this.kioskId = kioskId;
            this.kioskName = kioskName;
        }
    }
}
